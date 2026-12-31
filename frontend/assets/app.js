const { createApp, ref, reactive, computed, onMounted } = Vue;

const API_BASE = window.PMS_CONFIG.apiBaseUrl;

const api = axios.create({
  baseURL: API_BASE,
  timeout: 30000
});

api.interceptors.request.use(cfg => {
  const token = localStorage.getItem('pms_token');
  if (token) cfg.headers['X-Auth-Token'] = token;
  return cfg;
});

createApp({
  setup() {
    // ---- Auth & Global UI ----
    const token = ref(localStorage.getItem('pms_token') || '');
    const currentUser = ref(JSON.parse(localStorage.getItem('pms_user') || 'null'));
    const loginForm = reactive({ username: 'admin', password: '123456' });
    const loginLoading = ref(false);

    const activeNav = ref('dashboard');
    const subTab = reactive({
      base: 'customers',
      sales: 'opportunities',
      contract: 'list',
      receivable: 'analytics',
      service: 'tickets',
      office: 'whereabouts',
      ai: 'clearance'
    });

    const toast = reactive({ show: false, text: '', type: 'info' });
    let toastTimer = null;
    function notify(text, type = 'success') {
      toast.text = text; toast.type = type; toast.show = true;
      clearTimeout(toastTimer);
      toastTimer = setTimeout(() => { toast.show = false; }, 3400);
    }

    async function callApi(fn, errFallback = '操作失败') {
      try {
        const resp = await fn();
        const body = resp.data;
        if (body && body.code === 200) return body.data;
        notify(body?.message || errFallback, 'error');
        return null;
      } catch (e) {
        if (e.response?.status === 401) {
          doLogout(false);
          notify('登录已过期，请重新登录', 'error');
          return null;
        }
        notify(e.response?.data?.message || e.message || errFallback, 'error');
        return null;
      }
    }

    async function doLogin() {
      loginLoading.value = true;
      const data = await callApi(() => api.post('/auth/login', loginForm), '登录失败');
      loginLoading.value = false;
      if (!data) return;
      token.value = data.token;
      currentUser.value = data.user;
      localStorage.setItem('pms_token', data.token);
      localStorage.setItem('pms_user', JSON.stringify(data.user));
      notify(`欢迎回来，${data.user.realName}（${data.user.position || data.user.role}）`);
      await initAllData();
    }

    function quickLogin(username) {
      loginForm.username = username;
      loginForm.password = '123456';
      doLogin();
    }

    async function doLogout(callServer = true) {
      if (callServer && token.value) {
        try { await api.post('/auth/logout'); } catch (_) {}
      }
      token.value = '';
      currentUser.value = null;
      localStorage.removeItem('pms_token');
      localStorage.removeItem('pms_user');
    }

    // ---- Dashboard & System ----
    const dashboard = ref(null);
    const sysLogs = ref([]);

    // ---- 4.1 Base Info ----
    const customers = ref([]);
    const customerKeyword = ref('');
    const customerModal = reactive({ open: false, form: {} });
    const customerDetailModal = reactive({ open: false, data: null, tab: 'contacts', contactForm: {} });
    const regions = ref([]);
    const regionModal = reactive({ open: false, form: {} });
    const staffList = ref([]);
    const staffModal = reactive({ open: false, form: {} });
    const selectedStaffIds = ref([]);
    const transferModal = reactive({ open: false, targetRegionId: '', reason: '季度片区业务调整' });
    const transferLogs = ref([]);
    const products = ref([]);
    const productFilter = reactive({ category: '', keyword: '' });
    const productModal = reactive({ open: false, form: {} });

    // ---- 4.2 Sales ----
    const visits = ref([]);
    const visitModal = reactive({ open: false, form: {} });
    const opportunities = ref([]);
    const oppFilter = reactive({ status: '', keyword: '' });
    const oppModal = reactive({ open: false, form: {} });
    const oppActionModal = reactive({ open: false, type: '', opp: null, selectedRegions: [], selectedStaff: [], closeReason: '' });
    const oppTrackModal = reactive({ open: false, opp: null, tracks: [], form: { stage: '技术交流', content: '', nextPlan: '' } });
    const quotes = ref([]);
    const quoteModal = reactive({ open: false, form: {}, selectedItems: [] });
    const stagnantList = ref([]);
    const stagnantFilter = reactive({
      minCaliber: '', maxCaliber: '', minPower: '', maxPower: '',
      minFlow: '', maxFlow: '', minHead: '', maxHead: '',
      material: '', minInlet: '', maxOutlet: '', includeCleared: false
    });
    const bids = ref([]);
    const bidModal = reactive({ open: false, form: {} });
    const bidSummaryModal = reactive({ open: false, bid: null, bidResult: 'WON', summary: '' });

    // ---- 4.3 Contract & 4.4 Price Book & 4.5 Receivable ----
    const contracts = ref([]);
    const contractKeyword = ref('');
    const contractModal = reactive({ open: false, form: {} });
    const approvalModal = reactive({ open: false, contract: null, nodes: [], comment: '同意通过' });
    const execModal = reactive({ open: false, form: {} });
    const priceBooks = ref([]);
    const priceFilter = reactive({ department: '', category: '' });
    const priceModal = reactive({ open: false, form: {} });
    const receivablePlans = ref([]);
    const receivablePayments = ref([]);
    const receivableAnalytics = ref(null);
    const receivableDim = ref('CONTRACT');
    const planModal = reactive({ open: false, form: {} });
    const paymentModal = reactive({ open: false, form: {} });

    // ---- 4.6 After-sales & 4S & IoT ----
    const tickets = ref([]);
    const ticketFilter = reactive({ status: '', serviceType: '' });
    const ticketModal = reactive({ open: false, form: {} });
    const ticketDetailModal = reactive({ open: false, ticket: null, tracks: [], trackForm: {}, completeEqNo: '', leaderName: '张明远', visitUser: '刘思涵', evalScore: 5, evalComment: '响应及时，现场问题彻底解决，非常满意。', contractEquipments: [] });
    const returnPumps = ref([]);
    const returnPumpKeyword = ref('');
    const returnPumpModal = reactive({ open: false, form: {} });
    const stagnantSpareParts = ref([]);
    const equipments = ref([]);
    const equipmentModal = reactive({ open: false, form: {} });
    const maintPlans = ref([]);
    const maintPlanScope = ref('');
    const maintPlanModal = reactive({ open: false, form: {} });
    const experiences = ref([]);
    const expKeyword = ref('');
    const expModal = reactive({ open: false, form: {} });
    const iotAnalytics = ref(null);
    const iotEquipFilter = ref('');
    const iotGranularity = ref('HOUR');
    const iotConfigModal = reactive({ open: false, form: {} });
    const iotRecordModal = reactive({ open: false, deviceConfigId: '', value: '' });

    // ---- 4.7 Notices & 4.8 Daily Office ----
    const notices = ref([]);
    const noticeFilter = reactive({ category: '', keyword: '' });
    const noticeModal = reactive({ open: false, form: {} });
    const noticeViewModal = reactive({ open: false, notice: null });
    const whereabouts = ref([]);
    const whereaboutsModal = reactive({ open: false, form: {} });
    const weeklyReports = ref([]);
    const weeklyReportModal = reactive({ open: false, form: {} });
    const reviewModal = reactive({ open: false, report: null, leaderComment: '' });

    // ---- AI Center ----
    const aiConfig = ref({ providerName: '', apiBaseUrl: '', modelName: '', enabled: true, temperature: 0.3, hasApiKey: false, apiKeyMasked: '' });
    const aiConfigModal = reactive({ open: false, form: {} });
    const aiLoading = ref(false);
    const aiResult = ref(null);
    const aiLogs = ref([]);
    const aiClearanceForm = reactive({ flowRate: 260, head: 125, motorPower: 110, caliber: 150, material: '316L', requirementText: '化工装置紧急替代，希望2周内交货' });
    const aiOppId = ref('');
    const aiFaultForm = reactive({ equipmentModel: 'ZA150-315-316L', symptom: '驱动端轴承温度升至78℃，水平振动超过5mm/s，伴随高频异响', ticketId: '' });
    const aiCopilotQuestion = ref('请全面评估当前逾期应收账款风险、呆滞库降库潜力以及远程设备报警处置优先级。');

    // ---- Data Loaders ----
    async function loadDashboard() {
      const d = await callApi(() => api.get('/dashboard/summary'));
      if (d) dashboard.value = d;
    }
    async function loadAiConfig() {
      const d = await callApi(() => api.get('/ai/config'));
      if (d) aiConfig.value = d;
    }
    async function loadAiLogs() {
      const d = await callApi(() => api.get('/ai/logs'));
      if (d) aiLogs.value = d;
    }
    async function loadCustomers() {
      const d = await callApi(() => api.get('/base/customers', { params: { keyword: customerKeyword.value } }));
      if (d) customers.value = d;
    }
    async function loadRegions() {
      const d = await callApi(() => api.get('/base/regions'));
      if (d) regions.value = d;
    }
    async function loadStaff() {
      const [s, t] = await Promise.all([
        callApi(() => api.get('/base/staff')),
        callApi(() => api.get('/base/staff/transfers'))
      ]);
      if (s) staffList.value = s;
      if (t) transferLogs.value = t;
    }
    async function loadProducts() {
      const d = await callApi(() => api.get('/base/products', { params: productFilter }));
      if (d) products.value = d;
    }
    async function loadStagnant() {
      const params = {};
      Object.entries(stagnantFilter).forEach(([k, v]) => { if (v !== '' && v !== null) params[k] = v; });
      const d = await callApi(() => api.get('/base/products/stagnant', { params }));
      if (d) stagnantList.value = d;
    }
    async function loadVisits() {
      const d = await callApi(() => api.get('/sales/visits'));
      if (d) visits.value = d;
    }
    async function loadOpportunities() {
      const d = await callApi(() => api.get('/sales/opportunities', { params: oppFilter }));
      if (d) {
        opportunities.value = d;
        if (!aiOppId.value && d.length > 0) aiOppId.value = d[0].id;
      }
    }
    async function loadQuotes() {
      const d = await callApi(() => api.get('/sales/quotes'));
      if (d) quotes.value = d;
    }
    async function loadBids() {
      const d = await callApi(() => api.get('/sales/bids'));
      if (d) bids.value = d;
    }
    async function loadContracts() {
      const d = await callApi(() => api.get('/contracts', { params: { keyword: contractKeyword.value } }));
      if (d) contracts.value = d;
    }
    async function loadPriceBooks() {
      const d = await callApi(() => api.get('/price-book', { params: priceFilter }));
      if (d) priceBooks.value = d;
    }
    async function loadReceivables() {
      const [plans, pays, ana] = await Promise.all([
        callApi(() => api.get('/receivables/plans')),
        callApi(() => api.get('/receivables/payments')),
        callApi(() => api.get('/receivables/analytics', { params: { dimension: receivableDim.value } }))
      ]);
      if (plans) receivablePlans.value = plans;
      if (pays) receivablePayments.value = pays;
      if (ana) receivableAnalytics.value = ana;
    }
    async function loadServiceModule() {
      const [tk, rp, sp, eq, mp, ex, iot] = await Promise.all([
        callApi(() => api.get('/service/tickets', { params: ticketFilter })),
        callApi(() => api.get('/service/return-pumps', { params: { contractCode: returnPumpKeyword.value } })),
        callApi(() => api.get('/base/products/stagnant', { params: { category: 'SPARE_PART', includeCleared: false } })),
        callApi(() => api.get('/service/equipments')),
        callApi(() => api.get('/service/maintenance-plans', { params: { planScope: maintPlanScope.value } })),
        callApi(() => api.get('/service/experiences', { params: { keyword: expKeyword.value } })),
        callApi(() => api.get('/service/iot/analytics', { params: { equipmentNo: iotEquipFilter.value, granularity: iotGranularity.value } }))
      ]);
      if (tk) tickets.value = tk;
      if (rp) returnPumps.value = rp;
      if (sp) stagnantSpareParts.value = sp;
      if (eq) equipments.value = eq;
      if (mp) maintPlans.value = mp;
      if (ex) experiences.value = ex;
      if (iot) iotAnalytics.value = iot;
    }
    async function loadNotices() {
      const d = await callApi(() => api.get('/office/notices', { params: noticeFilter }));
      if (d) notices.value = d;
    }
    async function loadOffice() {
      const [w, r] = await Promise.all([
        callApi(() => api.get('/office/whereabouts')),
        callApi(() => api.get('/office/weekly-reports'))
      ]);
      if (w) whereabouts.value = w;
      if (r) weeklyReports.value = r;
    }
    async function loadSysLogs() {
      const d = await callApi(() => api.get('/sys/logs'));
      if (d) sysLogs.value = d;
    }

    async function initAllData() {
      await Promise.all([
        loadDashboard(), loadAiConfig(), loadCustomers(), loadRegions(),
        loadStaff(), loadProducts(), loadOpportunities(), loadContracts()
      ]);
    }

    async function switchNav(nav) {
      activeNav.value = nav;
      if (nav === 'dashboard') await loadDashboard();
      if (nav === 'ai') { await loadAiConfig(); await loadAiLogs(); await loadOpportunities(); }
      if (nav === 'base') { await loadCustomers(); await loadRegions(); await loadStaff(); await loadProducts(); }
      if (nav === 'sales') { await loadVisits(); await loadOpportunities(); await loadProducts(); await loadQuotes(); await loadStagnant(); await loadBids(); }
      if (nav === 'contract') { await loadContracts(); await loadCustomers(); await loadOpportunities(); }
      if (nav === 'price') { await loadPriceBooks(); await loadProducts(); }
      if (nav === 'receivable') { await loadReceivables(); await loadContracts(); }
      if (nav === 'service') { await loadServiceModule(); await loadContracts(); }
      if (nav === 'notice') { await loadNotices(); }
      if (nav === 'office') { await loadOffice(); }
      if (nav === 'logs') { await loadSysLogs(); }
    }

    // ---- 4.1 Actions ----
    function openCustomerModal(row = null) {
      customerModal.form = row ? { ...row } : { creditRating: 'AA', buyerType: '国企', regionId: regions.value[0]?.id };
      customerModal.open = true;
    }
    async function saveCustomer() {
      const d = await callApi(() => api.post('/base/customers', customerModal.form));
      if (!d) return;
      customerModal.open = false;
      notify('客户档案已保存');
      await loadCustomers();
    }
    async function deleteCustomer(id) {
      if (!confirm('确认删除该客户？')) return;
      const ok = await callApi(() => api.delete(`/base/customers/${id}`));
      if (ok !== null) { notify('客户已删除'); await loadCustomers(); }
    }
    async function openCustomerDetail(id) {
      const d = await callApi(() => api.get(`/base/customers/${id}/detail`));
      if (!d) return;
      customerDetailModal.data = d;
      customerDetailModal.tab = 'contacts';
      customerDetailModal.contactForm = { customerId: id, gender: '男', roleLevel: '部门主管' };
      customerDetailModal.open = true;
    }
    async function saveContact() {
      const d = await callApi(() => api.post('/base/contacts', customerDetailModal.contactForm));
      if (!d) return;
      notify('关键人物已添加');
      await openCustomerDetail(customerDetailModal.data.customer.id);
    }
    async function deleteContact(id) {
      await callApi(() => api.delete(`/base/contacts/${id}`));
      notify('已删除关键人物');
      await openCustomerDetail(customerDetailModal.data.customer.id);
    }

    function openRegionModal(row = null) {
      regionModal.form = row ? { ...row } : { parentDept: '销售处' };
      regionModal.open = true;
    }
    async function saveRegion() {
      const d = await callApi(() => api.post('/base/regions', regionModal.form));
      if (!d) return;
      regionModal.open = false; notify('片区保存成功'); await loadRegions();
    }
    function openStaffModal(row = null) {
      staffModal.form = row ? { ...row } : { role: 'SALES', department: '销售处', gender: '男', regionId: regions.value[0]?.id };
      staffModal.open = true;
    }
    async function saveStaff() {
      const d = await callApi(() => api.post('/base/staff', staffModal.form));
      if (!d) return;
      staffModal.open = false; notify('营销人员保存成功'); await loadStaff();
    }
    function openTransferModal() {
      if (selectedStaffIds.value.length === 0) return notify('请先勾选至少一名待调动人员', 'error');
      transferModal.targetRegionId = regions.value[0]?.id || '';
      transferModal.open = true;
    }
    async function executeTransfer() {
      const d = await callApi(() => api.post('/base/staff/transfer', {
        userIds: selectedStaffIds.value,
        targetRegionId: Number(transferModal.targetRegionId),
        reason: transferModal.reason
      }));
      if (!d) return;
      transferModal.open = false;
      selectedStaffIds.value = [];
      notify(`已完成 ${d.length} 名人员的片区调动`);
      await loadStaff();
    }
    function openProductModal(row = null) {
      productModal.form = row ? { ...row } : { category: 'SINGLE_PUMP', deliveryCycleDays: 30, stockQty: 2, isStagnant: false };
      productModal.open = true;
    }
    async function saveProduct() {
      const d = await callApi(() => api.post('/base/products', productModal.form));
      if (!d) return;
      productModal.open = false; notify('产品信息已保存'); await loadProducts();
    }
    async function uploadAttachment(event, bizType, bizId, targetObj, fieldName) {
      const file = event.target.files?.[0];
      if (!file) return;
      const fd = new FormData();
      fd.append('file', file);
      fd.append('bizType', bizType);
      if (bizId) fd.append('bizId', bizId);
      const d = await callApi(() => api.post('/files/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } }));
      if (d) {
        targetObj[fieldName] = d.fileName;
        notify(`附件「${d.fileName}」上传成功`);
      }
    }

    // ---- 4.2 Actions ----
    function openVisitModal() {
      visitModal.form = { visitDate: new Date().toISOString().slice(0, 10) };
      visitModal.open = true;
    }
    async function saveVisit() {
      const d = await callApi(() => api.post('/sales/visits', visitModal.form));
      if (!d) return;
      visitModal.open = false; notify('客户来访登记成功'); await loadVisits();
    }
    function openOppModal(row = null) {
      oppModal.form = row ? { ...row } : { deptName: '销售处', source: '老客户技改', originRegionName: '西南片区' };
      oppModal.open = true;
    }
    async function saveOpp() {
      const d = await callApi(() => api.post('/sales/opportunities', oppModal.form));
      if (!d) return;
      oppModal.open = false; notify('销售机会已保存'); await loadOpportunities();
    }
    async function deleteOpp(id) {
      if (!confirm('确认删除该草稿机会？')) return;
      const ok = await callApi(() => api.delete(`/sales/opportunities/${id}`));
      if (ok !== null) { notify('已删除'); await loadOpportunities(); }
    }
    async function submitOpp(id) {
      const d = await callApi(() => api.post(`/sales/opportunities/${id}/submit`));
      if (d) { notify('机会已提交至片区负责人（提交后不可改删）'); await loadOpportunities(); }
    }
    function openOppAction(type, opp) {
      oppActionModal.type = type;
      oppActionModal.opp = opp;
      oppActionModal.selectedRegions = opp.sharedRegionNames ? opp.sharedRegionNames.split(',').filter(Boolean) : [];
      oppActionModal.selectedStaff = opp.assignedUserNames ? opp.assignedUserNames.split(',').filter(Boolean) : [];
      oppActionModal.closeReason = '';
      oppActionModal.open = true;
    }
    async function submitOppAction() {
      const id = oppActionModal.opp.id;
      let d = null;
      if (oppActionModal.type === 'transfer') {
        d = await callApi(() => api.post(`/sales/opportunities/${id}/transfer`, { regionNames: oppActionModal.selectedRegions }));
      } else if (oppActionModal.type === 'assign') {
        d = await callApi(() => api.post(`/sales/opportunities/${id}/assign`, { staffNames: oppActionModal.selectedStaff }));
      } else if (oppActionModal.type === 'close') {
        d = await callApi(() => api.post(`/sales/opportunities/${id}/close`, { reason: oppActionModal.closeReason }));
      }
      if (!d) return;
      oppActionModal.open = false; notify('操作成功'); await loadOpportunities();
    }
    async function openOppTrack(opp) {
      const list = await callApi(() => api.get(`/sales/opportunities/${opp.id}/tracks`));
      oppTrackModal.opp = opp;
      oppTrackModal.tracks = list || [];
      oppTrackModal.form = { stage: '商务谈判', content: '', nextPlan: '' };
      oppTrackModal.open = true;
    }
    async function addOppTrack() {
      const d = await callApi(() => api.post(`/sales/opportunities/${oppTrackModal.opp.id}/tracks`, oppTrackModal.form));
      if (!d) return;
      notify('跟踪记录已录入');
      await openOppTrack(oppTrackModal.opp);
      await loadOpportunities();
    }

    function openQuoteModal() {
      quoteModal.form = { opportunityId: opportunities.value[0]?.id || '', deptName: '销售处', discountRate: 0.95 };
      quoteModal.selectedItems = products.value.slice(0, 1).map(p => ({ productId: p.id, name: p.name, model: p.modelCode, qty: 1, unitPrice: Number(p.basePrice || 0) }));
      quoteModal.open = true;
    }
    function toggleQuoteProduct(p) {
      const idx = quoteModal.selectedItems.findIndex(x => x.productId === p.id);
      if (idx >= 0) quoteModal.selectedItems.splice(idx, 1);
      else quoteModal.selectedItems.push({ productId: p.id, name: p.name, model: p.modelCode, qty: 1, unitPrice: Number(p.basePrice || 0) });
    }
    const quoteTotalComputed = computed(() =>
      quoteModal.selectedItems.reduce((sum, x) => sum + (Number(x.qty || 0) * Number(x.unitPrice || 0)), 0)
    );
    async function saveQuote() {
      const payload = {
        ...quoteModal.form,
        itemsJson: JSON.stringify(quoteModal.selectedItems),
        totalAmount: quoteTotalComputed.value
      };
      const d = await callApi(() => api.post('/sales/quotes', payload));
      if (!d) return;
      quoteModal.open = false; notify('销售报价单已生成'); await loadQuotes();
    }
    async function clearStagnant(productId) {
      if (!confirm('确认锁定该呆滞产品降库？锁定后其他销售人员将不可见，并可在合同明细中关联选用。')) return;
      const d = await callApi(() => api.post(`/base/products/${productId}/clear`));
      if (d) { notify('呆滞产品已成功降库锁定'); await loadStagnant(); await loadServiceModule(); }
    }
    async function adjustStagnantPrice(p) {
      const val = prompt(`请输入「${p.name}」的新呆滞降库价格（当前 ¥${p.stagnantPrice}）：`, p.stagnantPrice);
      if (!val || isNaN(Number(val))) return;
      const d = await callApi(() => api.put(`/base/products/${p.id}/stagnant-price`, { stagnantPrice: Number(val) }));
      if (d) { notify('呆滞价格已更新'); await loadStagnant(); }
    }
    function openBidModal() {
      bidModal.form = { opportunityId: opportunities.value[0]?.id || '', bidDate: new Date().toISOString().slice(0, 10), bidDocName: '' };
      bidModal.open = true;
    }
    async function saveBid() {
      const d = await callApi(() => api.post('/sales/bids', bidModal.form));
      if (!d) return;
      bidModal.open = false; notify('投标申请已创建，等待审批'); await loadBids();
    }
    async function approveBid(id, approved) {
      const comment = prompt(approved ? '请输入审批通过意见：' : '请输入驳回原因：', approved ? '技术方案及报价合理，同意投标' : '报价偏低需重新核算');
      if (comment === null) return;
      const d = await callApi(() => api.post(`/sales/bids/${id}/approve`, { approved, comment }));
      if (d) { notify(approved ? '标书已审批通过' : '标书已驳回'); await loadBids(); }
    }
    function openBidSummary(b) {
      bidSummaryModal.bid = b; bidSummaryModal.bidResult = 'WON'; bidSummaryModal.summary = '';
      bidSummaryModal.open = true;
    }
    async function submitBidSummary() {
      const d = await callApi(() => api.post(`/sales/bids/${bidSummaryModal.bid.id}/summarize`, {
        bidResult: bidSummaryModal.bidResult, summary: bidSummaryModal.summary
      }));
      if (!d) return;
      bidSummaryModal.open = false; notify('投标总结已归档并联动更新关联商机状态');
      await loadBids(); await loadOpportunities();
    }

    // ---- 4.3, 4.4, 4.5 Actions ----
    function openContractModal(row = null) {
      contractModal.form = row ? { ...row } : {
        customerId: customers.value[0]?.id || '', deptName: '销售处',
        signedDate: new Date().toISOString().slice(0, 10)
      };
      contractModal.open = true;
    }
    async function saveContract() {
      const { signedDate, deliveryDate } = contractModal.form;
      if (signedDate && deliveryDate && deliveryDate < signedDate) {
        notify('交货日期不能早于签订日期', 'error');
        return;
      }
      const d = await callApi(() => api.post('/contracts', contractModal.form));
      if (!d) return;
      contractModal.open = false; notify('合同已保存'); await loadContracts();
    }
    async function submitContractApproval(c) {
      const d = await callApi(() => api.post(`/contracts/${c.id}/submit-approval`, []));
      if (!d) return;
      notify('已提交三级审批流');
      await loadContracts();
      await openApprovalModal(c);
    }
    async function openApprovalModal(c) {
      const nodes = await callApi(() => api.get(`/contracts/${c.id}/approval-nodes`));
      approvalModal.contract = c;
      approvalModal.nodes = nodes || [];
      approvalModal.comment = '条款合规，审批通过';
      approvalModal.open = true;
    }
    function approvalNodeBadge(status) {
      const map = {
        PENDING: ['待审批', 'badge-blue'],
        APPROVED: ['已通过', 'badge-green'],
        REJECTED: ['已驳回', 'badge-red']
      };
      return map[status] || [status || '-', 'badge-slate'];
    }
    function isCurrentApprovalStep(node) {
      if (!node || node.status !== 'PENDING') return false;
      return approvalModal.nodes
        .filter(x => (x.stepOrder ?? 0) < (node.stepOrder ?? 0))
        .every(x => x.status === 'APPROVED');
    }
    function canApproveNode(node) {
      if (!isCurrentApprovalStep(node)) return false;
      if (!approvalModal.contract || approvalModal.contract.approvalStatus !== 'IN_APPROVAL') return false;
      const requiredRole = node.approverRole;
      if (!requiredRole) return true;
      return (currentUser.value?.role || '').toUpperCase() === requiredRole.toUpperCase();
    }
    function approvalRoleHint(node) {
      if (!isCurrentApprovalStep(node)) return '等待前置节点审批通过';
      const roleMap = {
        REGION_MANAGER: '片区经理（小c/小d）',
        TECH_REVIEWER: '技术评审（小b）',
        ADMIN: '市场部总监（小a）'
      };
      return `需「${roleMap[node.approverRole] || node.approverRole}」角色审批`;
    }
    async function handleApprovalNode(nodeId, approved) {
      const d = await callApi(() => api.post(`/contracts/${approvalModal.contract.id}/approve/${nodeId}`, {
        approved, comment: approvalModal.comment
      }));
      if (!d) return;
      notify(approved ? '节点审批通过' : '节点已驳回');
      await loadContracts();
      await openApprovalModal(d);
    }
    function openExecModal(c) {
      execModal.form = {
        id: c.id, contractCode: c.contractCode, executionStatus: c.executionStatus,
        designProgress: c.designProgress || 0, procurementProgress: c.procurementProgress || 0,
        machiningProgress: c.machiningProgress || 0, assemblyProgress: c.assemblyProgress || 0,
        executionNote: c.executionNote || ''
      };
      execModal.open = true;
    }
    async function saveExecution() {
      const d = await callApi(() => api.put(`/contracts/${execModal.form.id}/execution`, execModal.form));
      if (!d) return;
      execModal.open = false; notify('合同执行动态已更新'); await loadContracts();
    }

    const PRICE_BOOK_DEPTS = ['销售处', '成套处', '外贸处'];
    function editablePriceDepts() {
      const u = currentUser.value;
      if (!u) return [];
      if ((u.role || '').toUpperCase() === 'ADMIN') return PRICE_BOOK_DEPTS;
      return PRICE_BOOK_DEPTS.includes(u.department) ? [u.department] : [];
    }
    function canCreatePriceBook() {
      return editablePriceDepts().length > 0;
    }
    function canEditPriceBook(item) {
      const u = currentUser.value;
      if (!u || !item) return false;
      if ((u.role || '').toUpperCase() === 'ADMIN') return true;
      return PRICE_BOOK_DEPTS.includes(u.department) && u.department === item.department;
    }
    function openPriceModal(row = null) {
      const depts = editablePriceDepts();
      priceModal.form = row ? { ...row } : { productId: products.value[0]?.id || '', department: depts[0] || '销售处' };
      priceModal.open = true;
    }
    async function savePriceBook() {
      const d = await callApi(() => api.post('/price-book', priceModal.form));
      if (!d) return;
      priceModal.open = false; notify('部门价格已保存'); await loadPriceBooks();
    }
    async function deletePriceBook(id) {
      await callApi(() => api.delete(`/price-book/${id}`));
      notify('已删除价格条目'); await loadPriceBooks();
    }

    function openPlanModal() {
      planModal.form = { contractId: contracts.value[0]?.id || '', stageName: '验收尾款', dueDate: new Date().toISOString().slice(0, 10) };
      planModal.open = true;
    }
    async function savePlan() {
      const amt = Number(planModal.form.plannedAmount);
      if (!planModal.form.contractId) return notify('请选择所属合同', 'error');
      if (!Number.isFinite(amt) || amt <= 0) return notify('计划应收金额必须大于0', 'error');
      const d = await callApi(() => api.post('/receivables/plans', planModal.form));
      if (!d) return;
      planModal.open = false; notify('应收账计划已保存'); await loadReceivables();
    }
    function openPaymentModal() {
      paymentModal.form = { contractId: contracts.value[0]?.id || '', paymentMethod: '银行电汇', paymentDate: new Date().toISOString().slice(0, 10) };
      paymentModal.open = true;
    }
    async function savePayment() {
      const amt = Number(paymentModal.form.amount);
      if (!paymentModal.form.contractId) return notify('请选择回款合同', 'error');
      if (!Number.isFinite(amt) || amt <= 0) return notify('本次到款金额必须大于0', 'error');
      const d = await callApi(() => api.post('/receivables/payments', paymentModal.form));
      if (!d) return;
      paymentModal.open = false;
      notify(`回款已入账！自动消账：${d.offsetDetail}`);
      await loadReceivables();
    }

    // ---- 4.6 Actions ----
    function canApproveWarranty(t) {
      const role = (currentUser.value?.role || '').toUpperCase();
      return !!t && t.warrantyApprovalStatus === 'PENDING' && t.status === 'PENDING_APPROVAL'
        && ['ADMIN', 'REGION_MANAGER'].includes(role);
    }
    function openTicketModal() {
      ticketModal.form = { serviceType: 'FAULT_HANDLING', contractId: contracts.value[0]?.id || '', assigneeName: '赵铁柱' };
      ticketModal.open = true;
    }
    async function saveTicket() {
      const d = await callApi(() => api.post('/service/tickets', ticketModal.form));
      if (!d) return;
      ticketModal.open = false;
      notify(d.serviceType === 'FREE_WARRANTY' ? '无偿三包工单已创建，等待费用审核' : '售后工单已创建并指派');
      await loadServiceModule();
    }
    async function approveWarranty(t, freeApproved) {
      const d = await callApi(() => api.post(`/service/tickets/${t.id}/approve-warranty`, { freeApproved, assigneeName: '赵铁柱' }));
      if (d) { notify(freeApproved ? '已批准无偿三包并派单' : '已转为有偿售后并派单'); await loadServiceModule(); }
    }
    async function openTicketDetail(t) {
      const [tracks, eqs] = await Promise.all([
        callApi(() => api.get(`/service/tickets/${t.id}/tracks`)),
        t.contractId ? callApi(() => api.get('/service/equipments', { params: { contractId: t.contractId } })) : Promise.resolve([])
      ]);
      ticketDetailModal.ticket = t;
      ticketDetailModal.tracks = tracks || [];
      ticketDetailModal.contractEquipments = eqs || [];
      ticketDetailModal.trackForm = { progressNote: '', replacedParts: '' };
      ticketDetailModal.completeEqNo = t.equipmentNo || (eqs?.[0]?.equipmentNo || '');
      ticketDetailModal.open = true;
    }
    async function addServiceTrack() {
      const d = await callApi(() => api.post(`/service/tickets/${ticketDetailModal.ticket.id}/tracks`, ticketDetailModal.trackForm));
      if (!d) return;
      notify('已录入售后执行记录');
      await openTicketDetail(ticketDetailModal.ticket);
      await loadServiceModule();
    }
    async function completeTicket() {
      const d = await callApi(() => api.post(`/service/tickets/${ticketDetailModal.ticket.id}/complete`, {
        equipmentNo: ticketDetailModal.completeEqNo, regionLeaderName: ticketDetailModal.leaderName
      }));
      if (!d) return;
      notify('已完结售后并推送片区领导确认回访');
      await openTicketDetail(d); await loadServiceModule();
    }
    async function assignVisit() {
      const d = await callApi(() => api.post(`/service/tickets/${ticketDetailModal.ticket.id}/assign-visit`, {
        visitAssigneeName: ticketDetailModal.visitUser
      }));
      if (!d) return;
      notify('已分配销售人员回访');
      await openTicketDetail(d); await loadServiceModule();
    }
    async function submitEvaluation() {
      const d = await callApi(() => api.post(`/service/tickets/${ticketDetailModal.ticket.id}/evaluate`, {
        score: Number(ticketDetailModal.evalScore), comment: ticketDetailModal.evalComment
      }));
      if (!d) return;
      notify('客户评价已提交，工单自动关闭');
      await openTicketDetail(d); await loadServiceModule();
    }
    function openEquipModal(row = null) {
      equipmentModal.form = row ? { ...row } : { contractId: contracts.value[0]?.id || '', status: 'RUNNING', equipmentCategory: '高压锅炉给水泵' };
      equipmentModal.open = true;
    }
    async function saveEquip() {
      const d = await callApi(() => api.post('/service/equipments', equipmentModal.form));
      if (!d) return;
      equipmentModal.open = false; notify('4S设备台账已保存'); await loadServiceModule();
    }
    function openMaintPlanModal() {
      maintPlanModal.form = { planScope: 'MODEL_CATEGORY', cycleDays: 90, nextDueDate: new Date().toISOString().slice(0, 10) };
      maintPlanModal.open = true;
    }
    async function saveMaintPlan() {
      const d = await callApi(() => api.post('/service/maintenance-plans', maintPlanModal.form));
      if (!d) return;
      maintPlanModal.open = false; notify('售后保养计划已保存'); await loadServiceModule();
    }
    function openExpModal() {
      expModal.form = { equipmentCategory: '石化流程泵' };
      expModal.open = true;
    }
    async function saveExp() {
      const d = await callApi(() => api.post('/service/experiences', expModal.form));
      if (!d) return;
      expModal.open = false; notify('4S维修经验已入库'); await loadServiceModule();
    }
    function openIotConfigModal() {
      iotConfigModal.form = { pointMode: 'REAL', meterType: 'TEMPERATURE', meterUnit: '℃', ratio: 1.0, analysisGroup: '火电给水泵监测模型' };
      iotConfigModal.open = true;
    }
    async function saveIotConfig() {
      const d = await callApi(() => api.post('/service/iot/configs', iotConfigModal.form));
      if (!d) return;
      iotConfigModal.open = false; notify('远程监测表计/点位已配置'); await loadServiceModule();
    }
    function openIotRecordModal(cfg) {
      iotRecordModal.deviceConfigId = cfg.id;
      iotRecordModal.value = cfg.latestValue || 50;
      iotRecordModal.open = true;
    }
    async function submitIotTelemetry() {
      const d = await callApi(() => api.post('/service/iot/telemetry', {
        deviceConfigId: Number(iotRecordModal.deviceConfigId), value: Number(iotRecordModal.value)
      }));
      if (!d) return;
      iotRecordModal.open = false;
      notify(d.isAlarm ? `触发越限报警：${d.alarmMsg}` : '遥测数据采集成功，状态正常', d.isAlarm ? 'error' : 'success');
      await loadServiceModule();
    }

    // ---- 4.7 & 4.8 Actions ----
    function openNoticeModal() {
      noticeModal.form = { category: 'POLICY', publishDept: '市场部内勤' };
      noticeModal.open = true;
    }
    async function saveNotice() {
      const d = await callApi(() => api.post('/office/notices', noticeModal.form));
      if (!d) return;
      noticeModal.open = false; notify('公司信息已发布'); await loadNotices();
    }
    async function viewNotice(id) {
      const d = await callApi(() => api.get(`/office/notices/${id}`));
      if (!d) return;
      noticeViewModal.notice = d; noticeViewModal.open = true;
      await loadNotices();
    }
    function openWhereaboutsModal() {
      whereaboutsModal.form = { planDate: new Date().toISOString().slice(0, 10), actualStatus: 'CLIENT_VISIT', regionName: currentUser.value?.regionName || '西南片区' };
      whereaboutsModal.open = true;
    }
    async function saveWhereabouts() {
      const d = await callApi(() => api.post('/office/whereabouts', whereaboutsModal.form));
      if (!d) return;
      whereaboutsModal.open = false; notify('去向信息已更新'); await loadOffice();
    }
    function openWeeklyReportModal() {
      weeklyReportModal.form = { weekLabel: '2026年第50周（12.08-12.14）', regionName: currentUser.value?.regionName || '西南片区' };
      weeklyReportModal.open = true;
    }
    async function saveWeeklyReport() {
      const d = await callApi(() => api.post('/office/weekly-reports', weeklyReportModal.form));
      if (!d) return;
      weeklyReportModal.open = false; notify('工作周报已提交'); await loadOffice();
    }
    function canReviewWeeklyReport() {
      return String(currentUser.value?.role || '').toUpperCase() === 'ADMIN';
    }
    function openReviewModal(r) {
      if (!canReviewWeeklyReport()) {
        notify('仅管理员账号可以进行领导批阅', 'error');
        return;
      }
      reviewModal.report = r; reviewModal.leaderComment = r.leaderComment || '工作扎实，继续推进重点项目签约与回款。';
      reviewModal.open = true;
    }
    async function submitReview() {
      if (!canReviewWeeklyReport()) {
        notify('仅管理员账号可以进行领导批阅', 'error');
        return;
      }
      const d = await callApi(() => api.post(`/office/weekly-reports/${reviewModal.report.id}/review`, { leaderComment: reviewModal.leaderComment }));
      if (!d) return;
      reviewModal.open = false; notify('周报已批阅'); await loadOffice();
    }

    // ---- AI Actions ----
    function openAiConfigModal() {
      aiConfigModal.form = { ...aiConfig.value, apiKey: aiConfig.value.hasApiKey ? '********' : '' };
      aiConfigModal.open = true;
    }
    async function saveAiConfig() {
      const d = await callApi(() => api.put('/ai/config', aiConfigModal.form));
      if (!d) return;
      aiConfig.value = d;
      aiConfigModal.open = false;
      notify(d.hasApiKey ? `大模型已配置为 ${d.modelName}` : '已保存，当前使用内置智能引擎降级模式');
    }
    async function runAiClearance() {
      aiLoading.value = true;
      const d = await callApi(() => api.post('/ai/clearance-match', aiClearanceForm));
      aiLoading.value = false;
      if (d) { aiResult.value = d; await loadAiLogs(); }
    }
    async function runAiOpportunity(oppIdOverride = null) {
      if (oppIdOverride) {
        aiOppId.value = oppIdOverride;
        activeNav.value = 'ai';
        subTab.ai = 'opportunity';
      }
      if (!aiOppId.value) return notify('请先选择一条销售机会', 'error');
      aiLoading.value = true;
      const d = await callApi(() => api.post('/ai/opportunity-diagnose', { opportunityId: Number(aiOppId.value) }));
      aiLoading.value = false;
      if (d) { aiResult.value = d; await loadAiLogs(); }
    }
    async function runAiFault(ticketOverride = null) {
      if (ticketOverride) {
        aiFaultForm.equipmentModel = ticketOverride.equipmentModel || '';
        aiFaultForm.symptom = ticketOverride.faultDesc || '';
        aiFaultForm.ticketId = ticketOverride.id;
        activeNav.value = 'ai';
        subTab.ai = 'fault';
      }
      aiLoading.value = true;
      const d = await callApi(() => api.post('/ai/fault-diagnose', {
        equipmentModel: aiFaultForm.equipmentModel,
        symptom: aiFaultForm.symptom,
        ticketId: aiFaultForm.ticketId ? Number(aiFaultForm.ticketId) : null
      }));
      aiLoading.value = false;
      if (d) { aiResult.value = d; await loadAiLogs(); }
    }
    async function runAiCopilot(customQ = null) {
      if (customQ) aiCopilotQuestion.value = customQ;
      aiLoading.value = true;
      const d = await callApi(() => api.post('/ai/copilot', { question: aiCopilotQuestion.value }));
      aiLoading.value = false;
      if (d) { aiResult.value = d; await loadAiLogs(); }
    }

    // ---- Helpers & SVG Chart Builders ----
    function fmtMoney(v) {
      if (v === null || v === undefined) return '¥0';
      return '¥' + Number(v).toLocaleString('zh-CN', { minimumFractionDigits: 0, maximumFractionDigits: 2 });
    }
    function catLabel(c) {
      return { SINGLE_PUMP: '单体设备', SPARE_PART: '备品备件', COMPLETE_SET: '设备成套' }[c] || c;
    }
    function statusBadge(s) {
      const map = {
        DRAFT: ['草稿', 'badge-gray'], SUBMITTED: ['已提交', 'badge-blue'], TRACKING: ['跟踪中', 'badge-slate'],
        WON: ['已中标', 'badge-green'], CLOSED: ['已关闭', 'badge-gray'],
        PENDING_APPROVAL: ['待审批', 'badge-amber'], IN_APPROVAL: ['审批中', 'badge-amber'],
        APPROVED: ['已通过', 'badge-green'], REJECTED: ['已驳回', 'badge-red'],
        PAID: ['已结清', 'badge-green'], PARTIAL: ['部分回款', 'badge-blue'], UNPAID: ['待回款', 'badge-amber'], OVERDUE: ['已逾期', 'badge-red'],
        ASSIGNED: ['已派单', 'badge-blue'], IN_PROGRESS: ['处理中', 'badge-slate'], COMPLETED: ['已完工待回访', 'badge-amber'], VISIT_ASSIGNED: ['待客户评价', 'badge-blue'],
        NORMAL: ['正常', 'badge-green'], ALARM: ['越限报警', 'badge-red'], OFFLINE: ['离线', 'badge-gray'],
        REVIEWED: ['已批阅', 'badge-green'], AVAILABLE: ['可降库', 'badge-amber'], CLEARED: ['已降库锁定', 'badge-green'],
        LOST: ['未中标', 'badge-red'], INVALID: ['废标', 'badge-red'], ABORTED: ['流标保留', 'badge-amber'], PENDING: ['待开标', 'badge-blue'],
        DUE_SOON: ['即将到期', 'badge-amber'], ACTIVE: ['计划中', 'badge-blue'],
        FAULT_HANDLING: ['故障处理', 'badge-red'], INSTALLATION: ['安装调试', 'badge-blue'], PAID_SERVICE: ['有偿售后', 'badge-amber'], FREE_WARRANTY: ['无偿三包', 'badge-green'],
        NEW_PRODUCT: ['新产品资料', 'badge-blue'], TRAINING: ['培训资料', 'badge-slate'], POLICY: ['公司政策', 'badge-green'],
        IN_OFFICE: ['在岗', 'badge-green'], BUSINESS_TRIP: ['出差', 'badge-blue'], CLIENT_VISIT: ['拜访客户', 'badge-slate'], SITE_SERVICE: ['现场售后', 'badge-amber'], LEAVE: ['请假', 'badge-gray']
      };
      return map[s] || [s || '-', 'badge-gray'];
    }

    const iotCurvePaths = computed(() => {
      const series = iotAnalytics.value?.telemetry || [];
      const gran = iotAnalytics.value?.granularity || iotGranularity.value || 'HOUR';
      const groups = {};
      series.forEach(p => {
        const key = `${p.meterId} (${p.metricType})`;
        if (!groups[key]) groups[key] = [];
        groups[key].push(p);
      });
      const palette = ['#2563eb', '#059669', '#dc2626', '#d97706', '#7c3aed'];
      let idx = 0;
      return Object.entries(groups).slice(0, 4).map(([label, pts]) => {
        const sorted = [...pts].sort((a, b) => String(a.recordedAt).localeCompare(String(b.recordedAt))).slice(-10);
        const vals = sorted.map(p => Number(p.metricValue || 0));
        const min = Math.min(...vals);
        const max = Math.max(...vals);
        const span = max - min || 1;
        const coords = sorted.map((p, i) => {
          const x = sorted.length === 1 ? 300 : 45 + (i * (510 / (sorted.length - 1)));
          const y = sorted.length === 1 ? 85 : 140 - ((Number(p.metricValue || 0) - min) / span) * 100;
          const rawLabel = String(p.bucketLabel || p.recordedAt || '');
          const timeLabel = gran === 'DAY' ? rawLabel.slice(5, 10) : rawLabel.slice(11, 16);
          return { x: Math.round(x), y: Math.round(y), val: p.metricValue, alarm: p.isAlarm, timeLabel };
        });
        const d = coords.map((c, i) => `${i === 0 ? 'M' : 'L'} ${c.x} ${c.y}`).join(' ');
        const color = palette[idx++ % palette.length];
        return { label, color, d, coords, unit: sorted[0]?.unit || '', min, max, bucketCount: sorted.length, granularity: gran };
      });
    });

    onMounted(() => {
      if (token.value) initAllData();
    });

    return {
      token, currentUser, loginForm, loginLoading, doLogin, quickLogin, doLogout,
      activeNav, subTab, switchNav, toast,
      dashboard, sysLogs,
      customers, customerKeyword, loadCustomers, customerModal, openCustomerModal, saveCustomer, deleteCustomer,
      customerDetailModal, openCustomerDetail, saveContact, deleteContact,
      regions, regionModal, openRegionModal, saveRegion,
      staffList, staffModal, openStaffModal, saveStaff, selectedStaffIds, transferModal, openTransferModal, executeTransfer, transferLogs,
      products, productFilter, loadProducts, productModal, openProductModal, saveProduct, uploadAttachment,
      visits, visitModal, openVisitModal, saveVisit,
      opportunities, oppFilter, loadOpportunities, oppModal, openOppModal, saveOpp, deleteOpp, submitOpp,
      oppActionModal, openOppAction, submitOppAction, oppTrackModal, openOppTrack, addOppTrack,
      quotes, quoteModal, openQuoteModal, toggleQuoteProduct, quoteTotalComputed, saveQuote,
      stagnantList, stagnantFilter, loadStagnant, clearStagnant, adjustStagnantPrice,
      bids, bidModal, openBidModal, saveBid, approveBid, bidSummaryModal, openBidSummary, submitBidSummary,
      contracts, contractKeyword, loadContracts, contractModal, openContractModal, saveContract,
      submitContractApproval, approvalModal, openApprovalModal, approvalNodeBadge, canApproveNode, approvalRoleHint, handleApprovalNode, execModal, openExecModal, saveExecution,
      priceBooks, priceFilter, loadPriceBooks, priceModal, editablePriceDepts, canCreatePriceBook, canEditPriceBook, openPriceModal, savePriceBook, deletePriceBook,
      receivablePlans, receivablePayments, receivableAnalytics, receivableDim, loadReceivables,
      planModal, openPlanModal, savePlan, paymentModal, openPaymentModal, savePayment,
      tickets, ticketFilter, ticketModal, openTicketModal, saveTicket, canApproveWarranty, approveWarranty,
      ticketDetailModal, openTicketDetail, addServiceTrack, completeTicket, assignVisit, submitEvaluation,
      returnPumps, returnPumpKeyword, returnPumpModal, stagnantSpareParts,
      equipments, equipmentModal, openEquipModal, saveEquip,
      maintPlans, maintPlanScope, maintPlanModal, openMaintPlanModal, saveMaintPlan,
      experiences, expKeyword, expModal, openExpModal, saveExp,
      iotAnalytics, iotEquipFilter, iotGranularity, iotConfigModal, openIotConfigModal, saveIotConfig,
      iotRecordModal, openIotRecordModal, submitIotTelemetry, iotCurvePaths, loadServiceModule,
      notices, noticeFilter, loadNotices, noticeModal, openNoticeModal, saveNotice, noticeViewModal, viewNotice,
      whereabouts, whereaboutsModal, openWhereaboutsModal, saveWhereabouts,
      weeklyReports, weeklyReportModal, openWeeklyReportModal, saveWeeklyReport, reviewModal, canReviewWeeklyReport, openReviewModal, submitReview,
      aiConfig, aiConfigModal, openAiConfigModal, saveAiConfig, aiLoading, aiResult, aiLogs,
      aiClearanceForm, runAiClearance, aiOppId, runAiOpportunity, aiFaultForm, runAiFault, aiCopilotQuestion, runAiCopilot,
      fmtMoney, catLabel, statusBadge
    };
  }
}).mount('#app');
