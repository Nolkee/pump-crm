export const businessPages = {
  sales: '销售管理', contracts: '合同管理', receivables: '应收账管理',
  service: '售后服务管理', publications: '公司信息发布', monitor: '设备运行监测',
};

const stateNames = {
  DRAFT: '草稿', SUBMITTED: '已提交', TRACKING: '跟踪中', CLOSED: '已关闭',
  ACTIVE: '有效', USED: '已降库', PENDING: '审批中', REJECTED: '已驳回',
  APPROVED: '已批准', ARCHIVED: '已归档', ISSUED: '已生成', WARRANTY: '待三包审核',
  IN_PROGRESS: '处理中', COMPLETED: '待确认', CALLBACK: '待回访', PUBLISHED: '已发布', DONE: '已维护',
};
const actionSpecs = {
  submit: ['提交'], share: ['传递片区', ['regions', '目标片区', 'regions[]']],
  assign: ['分配员工', ['assignees', '跟踪员工', 'employees[]']],
  close: ['关闭机会', ['reason', '关闭原因', 'textarea']],
  end: ['结束跟踪', ['reason', '结束原因', 'textarea']],
  reserve: ['预留降库库存'], release: ['释放预留'], issue: ['生成报价'],
  approve: ['批准', ['reason', '审批意见', 'textarea', false]],
  reject: ['驳回', ['reason', '驳回原因', 'textarea']],
  bidResult: ['归档投标结果', ['result', '投标结果', 'select', true, { WON: '中标', LOST: '未中标', VOID: '废标', NO_BID: '流标' }],
    ['summary', '投标总结', 'textarea']],
  dispatch: ['指派售后人员', ['handler', '处理人员', 'employees']],
  warrantyFree: ['审核为免费'], warrantyPaid: ['审核为收费'],
  complete: ['提交服务完结', ['serial', '合同设备编号', 'serial'], ['resolution', '处理结果', 'textarea']],
  callback: ['确认并分配回访', ['reviewer', '回访人员', 'employees']],
  review: ['评价并关闭', ['score', '评分（1 至 5）', 'integer'], ['evaluation', '回访评价', 'textarea']],
  publish: ['发布'], withdraw: ['撤回'], maintained: ['记录完成', ['result', '维护结果', 'textarea']],
};
const serviceSearch = { returnPump: '返厂泵查询', repair: '维修进度查询' };
const staffCodes = new Set(['M001', 'S001', 'T001', 'E001']);
const systemFields = {
  origin: '登记片区', regions: '传递片区', assignees: '跟踪人员', closedReason: '关闭原因',
  total: '报价合计（元）', result: '结果', summary: '投标总结', handler: '售后处理人',
  reviewer: '回访人员', fee: '三包审核结论', serial: '设备编号', resolution: '处理结果',
  score: '回访评分', evaluation: '回访评价', completed: '完成日期', reserved: '已预留',
  contractId: '降库关联合同',
};

export function installBusiness({ node, button, api, table, pageHead, editor, formFields, dialog, notice, refresh }) {
  let schema;
  let options;
  let masters;
  let identity;
  const lookup = (key, row) => {
    const raw = key.endsWith('[]') ? key.slice(0, -2) : key;
    if (raw === 'serial') {
      const candidates = [...options.contractLine, ...options.equipment].filter(item =>
        item.fields.parentId === row.parentId && item.fields.serial);
      return [...new Set(candidates.map(item => item.fields.serial))].map(serial => [serial, serial]);
    }
    if (masters[raw]) {
      return masters[raw].filter(item => raw !== 'employees' || staffCodes.has(item.code))
        .map(item => [item.id, raw === 'products' ? item.model + ' · ' + item.name : item.name]);
    }
    return (options[raw] || []).map(item => [item.id, item.label]);
  };

  const state = row => row.kind === 'inventory' && row.state === 'ACTIVE' && row.fields.reserved
    ? '已预留' : stateNames[row.state] || row.state;

  const display = (field, value, row) => {
    if (value == null || value === '') return '';
    if (field.options) return field.options[value] || value;
    if (field.type.endsWith('[]')) return value.map(id => lookup(field.type, row).find(([key]) => key === id)?.[1] || id).join('、');
    return lookup(field.type, row).find(([id]) => id === value)?.[1] ?? value;
  };

  const href = (row, fallback) => '#' + (schema[row.kind].group || fallback) + '/' + row.kind + '/' + row.id;
  const label = row => row.fields.name || row.fields.code || row.fields.date || row.fields.timestamp || schema[row.kind].title;
  const link = (row, page) => node('a', { href: href(row, page), class: 'link-button' }, label(row));
  const fieldObject = ([key, label, type, required = true, options]) => ({ key, label, type, required, options });

  async function prepare(session, data) {
    identity = session;
    masters = data;
    [schema, options] = await Promise.all([schema || api('business/schema'), api('business/options')]);
  }

  function control(field, value, row) {
    let input;
    const attrs = { name: field.key, required: field.required };
    if (field.type === 'textarea') {
      input = node('textarea', { ...attrs, rows: 4, maxlength: 4000 });
    } else if (field.options || Object.hasOwn(schema, field.type) || masters[field.type] ||
               field.type.endsWith('[]') || field.type === 'serial') {
      const multiple = field.type.endsWith('[]');
      let choices = field.options ? Object.entries(field.options) : lookup(field.type, row);
      if (field.key === 'parentId' && field.type === 'contract') {
        const active = new Set(options.contract.filter(item => item.fields.state === 'ACTIVE').map(item => item.id));
        choices = choices.filter(([id]) => active.has(id));
      }
      input = node('select', { ...attrs, multiple, size: multiple ? Math.min(6, Math.max(3, choices.length)) : null },
        multiple ? null : node('option', { value: '' }, '请选择'),
        choices.map(([id, label]) => node('option', { value: id }, label)));
      if (multiple) Array.from(input.options).forEach(option => { option.selected = (value || []).map(String).includes(option.value); });
    } else if (['money', 'integer', 'decimal'].includes(field.type)) {
      input = node('input', { ...attrs, type: 'number', min: field.type === 'decimal' ? null : 0,
        step: field.type === 'money' ? '0.01' : field.type === 'integer' ? '1' : 'any' });
    } else {
      input = node('input', { ...attrs, type: ['date', 'datetime-local'].includes(field.type) ? field.type : 'text',
        maxlength: field.key === 'code' ? 100 : 250 });
    }
    if (!field.type.endsWith('[]')) input.value = value ?? '';
    return node('label', { class: field.type === 'textarea' || field.type.endsWith('[]') ? 'wide' : '' }, field.label, input);
  }

  function collect(fields, values) {
    return Object.fromEntries(fields.map(field => [field.key, field.type.endsWith('[]')
      ? values.getAll(field.key).map(Number) : values.get(field.key)?.trim()]));
  }

  function showEditor(title, submit, fields, values, row, run, details = []) {
    editor(title, submit, async payload => run(collect(fields, payload)));
    formFields.append(...details, ...fields.map(field => control(field, values[field.key], row)));
    dialog.showModal();
  }

  function edit(type, row, parent, page) {
    const cfg = schema[type];
    const values = row?.fields || {};
    const fields = cfg.fields;
    const guidance = [];
    if (type === 'quoteLine') guidance.push(node('p', { class: 'wide muted' }, '目录产品自动使用报价人所属部门的价格。服务项填写名称和单价。'));
    if (type === 'point') guidance.push(node('p', { class: 'wide muted' }, '虚点以同一设备实点计算。公式填写如 FLOW:1.2,PRESSURE:-0.5，只有同一时刻的数据参与计算。'));
    showEditor((row ? '编辑' : '新增') + cfg.title, '保存', fields, values, row, async payload => {
      const result = await api(row ? 'business/record/' + row.id : 'business/list/' + type + (parent ? '?parentId=' + parent.id : ''), {
        method: row ? 'PUT' : 'POST', body: { version: row?.version, fields: payload },
      });
      if (!row && !parent) location.hash = href(result, page);
      return '已保存' + cfg.title;
    }, guidance);
  }

  function runAction(row, key) {
    const [title, ...spec] = actionSpecs[key];
    const fields = spec.map(fieldObject);
    if (key === 'submit' && ['bid', 'contract'].includes(row.kind)) {
      fields.push(fieldObject(['approvers', '审批人员（按下方顺序）', 'employees[]']));
    }
    const details = fields.length ? [] : [node('p', { class: 'muted wide' }, '确认对「' + label(row) + '」执行“' + title + '”？')];
    showEditor(title, '确认' + title, fields, {}, row, async payload => {
      await api('business/record/' + row.id + '/action/' + key, {
        method: 'POST', body: { version: row.version, fields: payload },
      });
      return '已' + title;
    }, details);
  }
  function remove(row, page) {
    editor('删除' + schema[row.kind].title, '删除记录', async () => {
      await api('business/record/' + row.id + '?version=' + row.version, { method: 'DELETE' });
      if (location.hash.endsWith('/' + row.id)) location.hash = '#' + page + '/' + row.kind;
      return '记录已删除';
    }, true);
    formFields.append(node('p', { class: 'wide muted' }, '确定删除「' + label(row) + '」？'));
    dialog.showModal();
  }

  function pricingRows(rows, page, type, actions) {
    const important = schema[type].fields.filter(field => !['textarea', 'datetime-local'].includes(field.type)).slice(0, 6);
    const columns = important.map(field => ({ key: field.key, label: field.label, transform: row => display(field, row.fields[field.key], row) }));
    if (!columns.length) columns.push({ label: '记录', transform: row => label(row) });
    if (schema[type].mode === 'flow' || ['inventory','maintenance'].includes(type)) columns.push({ label: '状态', tag: true, transform: state });
    return table(schema[type].title, columns, rows, actions || (row => [link(row, page)]));
  }

  function tabs(page, current) {
    return node('nav', { class: 'business-tabs', 'aria-label': businessPages[page] + '子模块' },
      Object.entries(schema).filter(([, cfg]) => cfg.group === page).map(([key, cfg]) =>
        node('a', { class: 'button ghost', href: '#' + page + '/' + key, 'aria-current': key === current ? 'page' : null }, cfg.title)),
      page === 'service' ? Object.entries(serviceSearch).map(([key, title]) =>
        node('a', { class: 'button ghost', href: '#service/' + key, 'aria-current': current === key ? 'page' : null }, title)) : null);
  }

  async function list(page, type) {
    const cfg = schema[type];
    const rows = await api('business/list/' + type);
    const search = node('input', { type: 'search', placeholder: '编号、名称或字段关键字' });
    const status = node('select', {}, node('option', { value: '' }, '全部状态'),
      [...new Set(rows.map(state))].map(value => node('option', { value }, value)));
    const target = node('div');
    const count = node('small', { role: 'status' });
    const advanced = type === 'inventory' ? inventoryFilters() : null;
    const update = () => {
      const phrase = search.value.trim().toLocaleLowerCase('zh-CN');
      const selection = rows.filter(row => (!status.value || state(row) === status.value) &&
        (!phrase || cfg.fields.some(field => String(display(field, row.fields[field.key], row)).toLocaleLowerCase('zh-CN').includes(phrase))) &&
        (!advanced || advanced.matches(row)));
      count.textContent = selection.length + ' 条记录';
      target.replaceChildren(pricingRows(selection, page, type));
    };
    search.addEventListener('input', update);
    status.addEventListener('change', update);
    advanced?.form.addEventListener('input', update);
    update();
    const write = cfg.mode !== 'child' && (identity.manager || (cfg.mode !== 'manager' && type !== 'notice'));
    return [
      pageHead(businessPages[page], cfg.title, node('div', { class: 'actions' },
        button('刷新', () => refresh()), write ? button('新增' + cfg.title, () => edit(type, null, null, page), 'button primary') : null)),
      tabs(page, type),
      type === 'maintenance' ? node('p', { class: 'business-alert' }, '到期维护 ' + rows.filter(row => row.state === 'ACTIVE' && row.fields.due <= localDate()).length + ' 项') : null,
      node('section', { class: 'panel' }, node('div', { class: 'filter-bar' }, node('label', {}, '搜索', search),
        node('label', {}, '状态', status), count), advanced?.form, target),
    ];
  }

  function inventoryFilters() {
    const keys = [['diameter', '口径'], ['power', '功率'], ['flow', '流量'], ['head', '扬程'],
      ['material', '材质'], ['inlet', '入口压力'], ['outlet', '出口压力']];
    const inputs = Object.fromEntries(keys.map(([key]) => [key, node('input', { type: key === 'material' ? 'search' : 'number', step: 'any' })]));
    const slow = node('input', { type: 'checkbox' });
    const spare = node('input', { type: 'checkbox' });
    const form = node('div', { class: 'filter-bar inventory-filters' }, keys.map(([key, title]) => node('label', {}, title, inputs[key])),
      node('label', {}, slow, '仅呆滞库存'), node('label', {}, spare, '仅备品备件'));
    return { form, matches: row => (!slow.checked || row.fields.category === 'SLOW') &&
      (!spare.checked || masters.products.some(product => product.id === row.fields.productId && product.category === 'PART')) &&
      keys.every(([key]) => !inputs[key].value || (key === 'material'
        ? String(row.fields[key] || '').includes(inputs[key].value) : row.fields[key] !== undefined && Number(row.fields[key]) === Number(inputs[key].value))) };
  }

  function localDate(offset = 0) {
    return new Date(Date.now() + (8 + offset * 24) * 3600000).toISOString().slice(0, 10);
  }

  function accountPanel(account) {
    const col = (key, label) => ({ key, label });
    return node('section', { class: 'panel detail-panel' },
      node('div', { class: 'panel-head' }, node('h2', {}, '合同收款及分期核销')),
      node('p', { class: 'business-copy' }, '合同总额 ¥' + account.total + ' · 到期应收 ¥' + account.due +
        ' · 已到账 ¥' + account.received + ' · 到期差额 ¥' + account.variance),
      table('收款分期', [col('name', '阶段'), col('due', '应收日期'), col('planned', '计划金额'),
        col('received', '已核销'), col('outstanding', '待收'),
        { label: '提醒', tag: true, transform: row => row.dueNow && Number(row.outstanding) ? '到期未结' : '' }], account.stages));
  }

  async function receivables() {
    const rows = await api('business/receivables');
    const departments = { SALES: '销售处', SYSTEMS: '成套处', EXPORT: '外贸处' };
    const department = node('select', {}, node('option', { value: '' }, '全厂'),
      Object.entries(departments).map(([key, text]) => node('option', { value: key }, text)));
    const region = node('select', {}, node('option', { value: '' }, '全部片区'),
      lookup('regions').map(([key, text]) => node('option', { value: key }, text)));
    const contract = node('input', { type: 'search', placeholder: '合同编号、合同名称或客户' });
    const overdue = node('input', { type: 'checkbox' });
    const content = node('div');
    const totals = node('p', { class: 'business-alert', role: 'status' });
    const cols = [['code', '合同编号'], ['name', '合同名称'], ['customer', '客户'], ['total', '合同金额'],
      ['due', '到期应收'], ['received', '已到账'], ['variance', '到期差额']].map(([key, label]) => ({ key, label }));
    const update = () => {
      const search = contract.value.toLowerCase().trim();
      const selection = rows.filter(row => (!department.value || row.department === department.value) &&
        (!region.value || Number(region.value) === row.regionId) && (!overdue.checked || row.variance > 0) &&
        [row.code, row.name, row.customer].some(value => value.toLowerCase().includes(search)));
      const sum = key => (selection.reduce((total, row) => total + Math.round(row[key] * 100), 0) / 100).toFixed(2);
      totals.textContent = selection.length + ' 份合同 · 到期应收 ¥' + sum('due') + ' · 已到账 ¥' + sum('received') + ' · 到期差额 ¥' + sum('variance');
      content.replaceChildren(table('应收账管理', cols, selection, row => [
        node('a', { href: '#receivables/contract/' + row.contractId, class: 'link-button' }, '查看分期与回款'),
      ]));
    };
    const bar = node('div', { class: 'filter-bar', oninput: update },
      node('label', {}, '部门', department), node('label', {}, '片区', region), node('label', {}, '合同', contract),
      node('label', {}, overdue, '仅到期未结'));
    update();
    return [pageHead('应收账管理', '按合同到期日顺序核销到账金额。', button('刷新', () => refresh())),
      totals, node('section', { class: 'panel' }, bar, content)];
  }

  function stageHistory(row) {
    const reviewers = row.fields.approvers || [];
    if (!reviewers.length) return null;
    const history = row.fields.approvalLog || [];
    const name = id => lookup('employees').find(([key]) => key === id)?.[1] || id;
    return node('section', { class: 'panel detail-panel' },
      node('div', { class: 'panel-head' }, node('h2', {}, '审批节点')),
      node('ol', { class: 'business-copy' }, reviewers.map((id, index) => {
        const event = history[index];
        return node('li', {}, name(id) + ' · ' + (event ? (event.result === 'approve' ? '已批准' : '已驳回') +
          ' · ' + event.date + (event.note ? ' · ' + event.note : '') : index === Number(row.fields.step) && row.state === 'PENDING' ? '待审批' : '未处理'));
      })));
  }

  function filePanel(row, files, upload) {
    const path = 'business/record/' + row.id + '/files';
    const form = node('form', { class: 'file-upload', onsubmit: async event => {
      event.preventDefault();
      const submit = event.currentTarget.querySelector('button');
      submit.disabled = true;
      try { await api(path, { method: 'POST', body: new FormData(event.currentTarget) }); await refresh('附件已上传'); }
      catch (error) { notice(error.message, true); }
      finally { submit.disabled = false; }
    } }, node('label', {}, '文件（单个最大 8 MB）', node('input', { type: 'file', name: 'files', multiple: true, required: true })),
    node('button', { type: 'submit', class: 'button ghost' }, '上传附件'));
    return node('section', { class: 'panel detail-panel' },
      node('div', { class: 'panel-head' }, node('h2', {}, '附件')), upload ? form : null,
      files.length ? node('ul', { class: 'files' }, files.map(file => node('li', {},
        node('a', { href: '/api/business/file/' + file.id }, file.filename),
        upload ? button('删除', () => {
          editor('删除附件', '确认删除', async () => {
            await api('business/file/' + file.id, { method: 'DELETE' });
            return '附件已删除';
          }, true);
          formFields.append(node('p', { class: 'wide' }, file.filename));
          dialog.showModal();
        }, 'link-button danger-link') : null))) : node('p', { class: 'empty' }, '暂无附件。'));
  }

  function quickQuote(parent) {
    showEditor('批量选产品', '添加报价明细', [fieldObject(['products', '目录产品（每项数量 1）', 'products[]'])],
      {}, parent, async payload => {
        await api('business/record/' + parent.id + '/quote-products', { method: 'POST', body: { productIds: payload.products } });
        return '已添加目录产品';
      });
  }

  function detailsOutline(cfg, row) {
    const existing = new Set(cfg.fields.map(field => field.key));
    const system = Object.entries(systemFields).filter(([key]) => !existing.has(key) && row.fields[key] != null)
      .map(([key, label]) => ({
        key, label, type: { origin: 'regions', regions: 'regions[]', assignees: 'employees[]', handler: 'employees', reviewer: 'employees',
          contractId: 'contract' }[key] || 'text',
        options: { fee: { FREE: '免费', PAID: '收费' }, result: { WON: '中标', LOST: '未中标', VOID: '废标', NO_BID: '流标' },
          reserved: { true: '是', false: '否' } }[key],
      }));
    return node('dl', { class: 'outline' }, [...cfg.fields, ...system].map(field =>
      node('div', {}, node('dt', {}, field.label), node('dd', { class: 'preserve' }, String(display(field, row.fields[field.key], row) || '—')))));
  }

  function monitor(row) {
    const start = node('input', { type: 'date', value: localDate(-7) });
    const end = node('input', { type: 'date', value: localDate() });
    const grain = node('select', {}, [['hour','每小时'],['day','每日'],['week','每周'],['month','每月']]
      .map(([key, label]) => node('option', { value: key, selected: key === 'hour' }, label)));
    const type = node('select', {}, node('option', { value: 'integrated' }, '集成趋势'), node('option', { value: 'split' }, '按点位展示'));
    const target = node('div', { class: 'business-copy', 'aria-live': 'polite' });
    let request = 0;
    const update = async () => {
      const token = ++request;
      try {
        const data = await api('business/series/' + row.id + '?' + new URLSearchParams({ grain: grain.value, from: start.value, to: end.value }));
        if (token !== request) return;
        const alerts = data.filter(s => s.latest?.alarm);
        target.replaceChildren(...[
          alerts.length ? node('p', { class: 'business-alert', role: 'alert' }, '超限报警：' + alerts.map(s => s.name + ' ' + s.latest.value + ' ' + s.unit).join('、')) : null,
          node('p', {}, data.filter(s => s.latest).map(s => s.name + ' ' + s.latest.value + ' ' + s.unit + '（' + s.latest.time.replace('T',' ') + '）').join('，') || '暂无采集样本'),
          type.value === 'integrated' ? chart(data, true) : data.map(s => chart([s], false)),
          data.map(s => table(s.name + '统计', ['time', 'average', 'low', 'high', 'count'].map((key, i) =>
            ({ key, label: ['时间','平均值','最低值','最高值','样本数'][i] })), s.buckets)),
        ].flat().filter(element => element != null));
      } catch (error) {
        if (token === request) target.textContent = error.message;
      }
    };
    const collect = button('导入样本', () => showEditor('导入采集样本', '导入',
      [fieldObject(['csv', '每行：时间,值', 'textarea'])], {}, row, async payload => {
        const result = await api('business/series/' + row.id + '/import', { method: 'POST', body: payload });
        return '已导入 ' + result.count + ' 条样本';
      }, [node('p', { class: 'wide muted' }, '时间格式 YYYY-MM-DDTHH:mm。可包含表头 timestamp,value。')]));
    update();
    const timer = setInterval(() => {
      if (!target.isConnected) clearInterval(timer);
      else update();
    }, 10000);
    return node('section', { class: 'panel detail-panel' },
      node('div', { class: 'panel-head' }, node('h2', {}, '设备参数、报警与历史统计'),
        identity.manager && row.kind === 'point' && row.fields.category === 'REAL' ? collect : null),
      node('div', { class: 'filter-bar', onchange: update }, node('label', {}, '起始日', start), node('label', {}, '结束日', end),
        node('label', {}, '粒度', grain), node('label', {}, '曲线', type), button('读取最新数据', update)), target);
  }

  function chart(series, normalize) {
    const data = series.filter(s => s.buckets.length);
    if (!data.length) return null;
    const ns = 'http://www.w3.org/2000/svg';
    const svg = document.createElementNS(ns, 'svg');
    svg.setAttribute('viewBox', '0 0 720 170');
    svg.setAttribute('role', 'img');
    svg.setAttribute('aria-label', normalize ? '各点位按自身量程归一后的趋势' : '点位平均值趋势');
    const colors = ['#00766a','#8f5c18','#536ab3','#9f4160'];
    const times = [...new Set(data.flatMap(s => s.buckets.map(b => b.time)))].sort();
    data.forEach((s, i) => {
      const scores = s.buckets.map(b => Number(b.average));
      const max = Math.max(...scores);
      const min = Math.min(...scores);
      const poly = document.createElementNS(ns, 'polyline');
      const points = s.buckets.map((b, index) => [18 + 684 * times.indexOf(b.time) / Math.max(1, times.length - 1),
        min === max ? 84 : 148 - 126 * (scores[index] - min) / (max - min)]);
      poly.setAttribute('points', points.map(p => p.join(',')).join(' '));
      poly.setAttribute('fill', 'none');
      poly.setAttribute('stroke', colors[i % colors.length]);
      poly.setAttribute('stroke-width', '3');
      svg.append(poly);
      for (const [x, y] of points) {
        const dot = document.createElementNS(ns, 'circle');
        dot.setAttribute('cx', x); dot.setAttribute('cy', y); dot.setAttribute('r', '3');
        dot.setAttribute('fill', colors[i % colors.length]); svg.append(dot);
      }
    });
    return node('figure', { class: 'business-chart' }, svg, node('figcaption', {},
      (normalize ? '各点位按自身量程显示 · ' : '') + data.map(s => s.name + '（' + s.unit + '）').join('、')));
  }

  async function detail(page, id) {
    const info = await api('business/record/' + id);
    const row = info.row;
    const cfg = schema[row.kind];
    const isChild = cfg.mode === 'child';
    const parentOption = Object.entries(options).find(([, rows]) => rows.some(item => item.id === row.parentId));
    const parentLink = isChild && parentOption ? '#' + page + '/' + parentOption[0] + '/' + row.parentId : '#' + page + '/' + (cfg.group ? row.kind : '');
    const sections = Object.entries(info.children).map(([type, rows]) => {
      const canAdd = info.childWrites.includes(type);
      return node('section', { class: 'panel detail-panel' },
        node('div', { class: 'panel-head' }, node('h2', {}, schema[type].title), node('div', { class: 'actions' },
          canAdd && type === 'quoteLine' ? button('批量选产品', () => quickQuote(row)) : null,
          canAdd ? button('新增' + schema[type].title, () => edit(type, null, row, page)) : null)),
        pricingRows(rows, page, type, child => [
          node('a', { class: 'link-button', href: href(child, page) }, '查看'),
          child.editable ? button('编辑', () => edit(type, child, row, page), 'link-button') : null,
        ]));
    });
    const quote = row.kind === 'quote' && info.children.quoteLine
      ? node('p', { class: 'business-alert' }, '明细合计 ¥' + (info.children.quoteLine.reduce((sum, item) =>
        sum + Math.round(Number(item.fields.price) * 100) * Number(item.fields.qty), 0) / 100).toFixed(2)) : null;
    const summary = row.kind === 'service' ? node('p', { class: 'business-copy' },
      node('a', { href: '#contracts/contract/' + row.parentId }, '查看主合同与设备明细'),
      ' · ', node('a', { href: '#sales/inventory' }, '查询替代品和预计交期')) : null;
    return [node('a', { class: 'back', href: page === 'receivables' && !isChild ? '#receivables' : parentLink }, '← 返回'),
      pageHead(label(row), cfg.title + ' · ' + state(row), node('div', { class: 'actions' },
        row.actions.map(key => button(actionSpecs[key][0], () => runAction(row, key), 'button primary')),
        row.editable ? button('编辑', () => edit(row.kind, row, null, page)) : null,
        row.editable ? button('删除', () => remove(row, page)) : null)),
      node('section', { class: 'panel' }, detailsOutline(cfg, row), summary),
      quote, stageHistory(row), cfg.files ? filePanel(row, info.files, info.canUpload) : null,
      info.account ? accountPanel(info.account) : null, ...sections,
      info.related.length ? node('section', { class: 'panel detail-panel' },
        node('div', { class: 'panel-head' }, node('h2', {}, '关联业务')),
        node('ul', { class: 'files' }, info.related.map(item => node('li', {}, schema[item.kind].title + ' · ', link(item, page))))) : null,
      ['point','analysisModel'].includes(row.kind) ? monitor(row) : null,
    ];
  }

  async function render(page, type, id, session, data) {
    await prepare(session, data);
    if (id) return detail(page, Number(id));
    if (page === 'receivables') return receivables();
    const types = Object.keys(schema).filter(key => schema[key].group === page);
    return list(page, types.includes(type) || page === 'service' && Object.hasOwn(serviceSearch, type) ? type : types[0]);
  }

  async function customerLinks(id, session, data) {
    await prepare(session, data);
    const rows = await api('business/customer/' + id);
    return rows.length ? node('section', { class: 'panel detail-panel' },
      node('div', { class: 'panel-head' }, node('h2', {}, '已关联的业务单据')),
      node('ul', { class: 'files' }, rows.map(row => node('li', {}, schema[row.kind].title + ' · ', link(row))))) : null;
  }

  return { render, customerLinks };
}
