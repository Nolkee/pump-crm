export const departments = { SALES: '销售处', SYSTEMS: '成套处', EXPORT: '外贸处' };
export const categories = { PUMP: '单体设备', PART: '备品备件', SYSTEM: '设备成套' };
const genders = { FEMALE: '女', MALE: '男', UNSPECIFIED: '未填写' };
const duties = { DECISION_MAKER: '决策者', SUPERVISOR: '部门主管', STAFF: '普通员工' };
export const referenceKinds = { OPPORTUNITY: '项目机会', CONTRACT: '合同信息', SERVICE: '售后信息', VISIT: '来访记录' };
const currency = new Intl.NumberFormat('zh-CN', { style: 'currency', currency: 'CNY' });
export const formatMoney = n => currency.format(n);
export const dateString = date => new Intl.DateTimeFormat('sv-SE', { timeZone: 'Asia/Shanghai' }).format(date);
export const today = () => dateString(new Date());
export const monday = () => {
  const day = new Date(today() + 'T12:00:00+08:00');
  const weekday = new Date(today() + 'T00:00:00Z').getUTCDay();
  return dateString(new Date(day.getTime() - ((weekday + 6) % 7) * 86400000));
};

const text = (key, label, max, required = false) => ({ key, label, max, required });
const area = (key, label, max, required = false) => ({ ...text(key, label, max, required), type: 'textarea' });
const option = (key, label, values, defaultValue) => ({ key, label, type: 'select', values, required: true, defaultValue });
const foreign = (key, label, lookup) => ({ ...option(key, label, null), lookup, numeric: true });
const date = (key, label, defaultValue) => ({ key, label, type: 'date', required: Boolean(defaultValue), defaultValue });
const number = (key, label, step, max = 9999999999.99) => ({
  key, label, type: 'number', step, max, required: true, numeric: true,
});
const col = (key, label, transform, css) => ({ key, label, transform, css });
const tag = (key, label, options) => ({ ...col(key, label, row => options[row[key]]), tag: true });
const link = (key, label, lookup, transform) => ({ ...col(key, label, transform), lookup });
const money = (key, label) => col(key, label, row => formatMoney(row[key]), 'amount');

export const configs = {
  customers: {
    title: '客户档案', unit: '客户', description: '维护客户基本资料、开票信息与关联业务记录。', detail: true,
    fields: [
      text('name', '客户名称', 150, true), foreign('regionId', '销售片区', 'regions'),
      text('industry', '所属行业', 80, true), text('buyerType', '买方属性', 80, true),
      text('phone', '联系电话', 40), text('billingPhone', '开票电话', 40),
      text('address', '客户地址', 250), text('billingAddress', '开票地址', 250),
    ],
    columns: [col('name', '客户名称'), link('regionId', '销售片区', 'regions'), col('industry', '所属行业'),
      col('buyerType', '买方属性'), col('phone', '联系电话')],
    filter: { key: 'regionId', label: '销售片区', lookup: 'regions' },
  },
  regions: {
    title: '销售片区', unit: '片区', description: '维护片区编号、名称以及所属部门。',
    fields: [text('name', '片区名称', 80, true), text('code', '片区编号', 24, true),
      option('department', '所属部门', departments)],
    columns: [col('name', '片区名称'), col('code', '片区编号'), tag('department', '所属部门', departments)],
    filter: { key: 'department', label: '所属部门', values: departments },
  },
  employees: {
    title: '营销人员', unit: '人员', description: '维护营销人员资料，并批量调整销售片区。',
    fields: [text('name', '姓名', 80, true), text('code', '人员编号', 24, true),
      foreign('regionId', '销售片区', 'regions'), text('position', '职务', 80, true),
      option('gender', '性别', genders, 'UNSPECIFIED'), date('birthday', '生日'), text('phone', '联系方式', 40)],
    columns: [col('name', '姓名'), col('code', '编号'), link('regionId', '销售片区', 'regions'),
      col('position', '职务'), col('phone', '联系方式')],
    filter: { key: 'regionId', label: '销售片区', lookup: 'regions' },
  },
  products: {
    title: '产品目录', unit: '产品', description: '查询单体设备、备品备件与设备成套，管理选型资料和附件。', detail: true,
    fields: [text('name', '产品名称', 120, true), text('model', '型号', 80, true),
      option('category', '产品分类', categories), number('listPrice', '目录价（元）', '.01'),
      number('weightKg', '重量（kg）', '.01'), number('leadDays', '交货周期（天）', '1', 3650),
      area('parameters', '技术参数', 1000), area('sample', '样本说明', 500)],
    columns: [col('name', '产品名称'), col('model', '型号'), tag('category', '产品分类', categories),
      money('listPrice', '目录价'), col('leadDays', '交期', row => row.leadDays + ' 天')],
    filter: { key: 'category', label: '产品分类', values: categories },
  },
  prices: {
    title: '部门价格本', unit: '价格', description: '按部门维护单泵、成套设备和备件的报价。同一型号可因部门而定价不同。',
    fields: [foreign('productId', '产品型号', 'products'), option('department', '所属部门', departments),
      number('unitPrice', '部门报价（元）', '.01'), area('note', '价格说明', 500)],
    columns: [link('productId', '产品型号', 'products'), col('productCategory', '产品分类',
      (row, data) => categories[data.products.find(p => p.id === row.productId)?.category]),
      tag('department', '所属部门', departments), money('unitPrice', '部门报价'), col('note', '价格说明')],
    filter: { key: 'department', label: '所属部门', values: departments },
  },
  itineraries: {
    title: '去向看板', unit: '去向', description: '按日期查询团队计划和实际去向。每位员工可更新本人的记录。',
    fields: [date('workDate', '去向日期', today), text('plannedPlace', '计划去向', 120, true),
      text('actualPlace', '实际去向', 120), area('note', '工作记录', 500)],
    columns: [link('employeeId', '员工', 'employees'), col('workDate', '日期', null, 'date'),
      col('plannedPlace', '计划去向'), col('actualPlace', '实际去向'), col('note', '工作记录')],
    filter: { key: 'employeeId', label: '营销人员', lookup: 'employees' },
    dateFilter: 'workDate', own: true,
  },
  reports: {
    title: '工作周报', unit: '周报', description: '填报本周工作总结和下周计划，支持从个人去向记录生成草稿。',
    fields: [date('weekStart', '周起始日期（星期一）', monday),
      area('summary', '本周工作总结', 2000, true), area('nextPlan', '下周工作计划', 2000, true)],
    columns: [link('employeeId', '填报人', 'employees'), col('weekStart', '周起始日期', null, 'date'),
      col('summary', '本周工作总结', null, 'report-text'), col('nextPlan', '下周工作计划', null, 'report-text')],
    filter: { key: 'employeeId', label: '填报员工', lookup: 'employees' },
    dateFilter: 'weekStart', own: true,
  },
  contacts: {
    title: '关键联系人', unit: '联系人',
    fields: [text('name', '姓名', 80, true), option('gender', '性别', genders, 'UNSPECIFIED'),
      date('birthday', '生日'), text('position', '职位', 80), text('phone', '联系方式', 40),
      option('duty', '职务属性', duties)],
    columns: [col('name', '姓名'), col('position', '职位'), tag('duty', '职务属性', duties),
      col('phone', '联系方式'), col('birthday', '生日'), col('gender', '性别', row => genders[row.gender])],
  },
  references: {
    title: '关联业务记录', unit: '关联记录',
    fields: [text('title', '记录标题', 150, true), option('kind', '业务类型', referenceKinds),
      text('sourceNumber', '来源单号', 80), date('recordDate', '登记日期', today), area('note', '备注', 1000)],
    columns: [col('title', '记录标题'), tag('kind', '业务类型', referenceKinds),
      col('sourceNumber', '来源单号'), col('recordDate', '登记日期'), col('note', '备注')],
  },
};
