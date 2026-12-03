import { businessPages, installBusiness } from './business.js';
import { categories, configs, departments, today } from './modules.js';

const main = document.querySelector('#main');
const dialog = document.querySelector('#editor');
const form = document.querySelector('#edit-form');
const formFields = document.querySelector('#form-fields');
const save = document.querySelector('#save-editor');
const formStatus = document.querySelector('#form-status');
const noticeBox = document.querySelector('#notice');
const activeRecords = new Set();
const data = {};
const modules = Object.keys(configs).filter(key => !['contacts', 'references'].includes(key));
const pageTitles = { dashboard: '营销工作台', ...businessPages, ...Object.fromEntries(modules.map(key => [key, configs[key].title])) };
let session;
let csrf;
let routeRender = 0;
let timer;
let pendingModel;
let submitting = false;

function node(tag, attributes = {}, ...children) {
  const el = document.createElement(tag);
  for (const [name, value] of Object.entries(attributes)) {
    if (name === 'class') el.className = value;
    else if (name.startsWith('on')) el.addEventListener(name.slice(2), value);
    else if (value !== false && value != null) el.setAttribute(name, value === true ? '' : value);
  }
  el.append(...children.flat().filter(child => child != null));
  return el;
}

const button = (label, onclick, css = 'button ghost', attributes = {}) =>
  node('button', { type: 'button', class: css, onclick, ...attributes }, label);

async function api(path, { body, method = 'GET', signal } = {}) {
  const headers = {};
  if (method !== 'GET') headers[csrf.header] = csrf.token;
  if (body && !(body instanceof FormData)) headers['Content-Type'] = 'application/json';
  const response = await fetch('/api/' + path, {
    method, headers, signal, cache: 'no-store', body: body instanceof FormData ? body : JSON.stringify(body),
  });
  if (response.status === 401) {
    location.assign('/login.html');
    throw new Error('请重新登录');
  }
  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || '请求失败（' + response.status + '）');
  }
  return response.status === 204 ? null : response.json();
}

async function loadData() {
  session = await api('session');
  const results = await Promise.all(modules.map(key => api(key)));
  modules.forEach((key, i) => { data[key] = results[i]; });
  document.querySelector('#identity').textContent = session.name + ' · ' + (session.manager ? '经理' : departments[session.department]);
  document.querySelector('.avatar').textContent = session.name.slice(0, 1);
}

function notice(text, error = false) {
  clearTimeout(timer);
  noticeBox.textContent = text;
  noticeBox.classList.toggle('error', error);
  noticeBox.hidden = false;
  timer = setTimeout(() => { noticeBox.hidden = true; }, 5200);
}

async function refresh(message) {
  if (message) notice(message);
  try {
    await loadData();
    await renderRoute();
  } catch (error) {
    notice('刷新失败：' + error.message, true);
  }
}

function valueOf(row, column) {
  if (column.transform) return column.transform(row, data);
  if (column.lookup) {
    const found = data[column.lookup]?.find(item => item.id === row[column.key]);
    return found ? displayName(column.lookup, found) : '';
  }
  return row[column.key];
}

function displayName(kind, record) {
  return kind === 'products' ? record.model + ' · ' + record.name : record.name;
}

function canCreate(key) {
  return session.manager || ['prices', 'itineraries', 'reports'].includes(key);
}

function canEdit(key, row) {
  return configs[key].own ? row.employeeId === session.employeeId : canCreate(key);
}

function rowTitle(key, row) {
  if (key === 'prices') return valueOf(row, configs.prices.columns[0]);
  return row.name || row.title || row.workDate || row.weekStart;
}

function table(title, columns, rows, actions, selectRow) {
  if (!rows.length) return node('p', { class: 'empty' }, '没有符合条件的记录。');
  const headings = columns.map(column => node('th', { scope: 'col' }, column.label));
  if (actions) headings.push(node('th', { scope: 'col' }, '操作'));
  const head = node('thead', {}, node('tr', {}, headings));
  const bodies = rows.map(row => {
    const cells = columns.map((column, i) => {
      const value = valueOf(row, column) ?? '';
      let content = value === '' ? '—' : String(value);
      if (column.tag && value) content = node('span', { class: 'tag' }, content);
      if (i === 0 && selectRow) {
        content = node('label', { class: 'row-select' }, node('input', {
          type: 'checkbox', 'aria-label': '选择 ' + value, checked: activeRecords.has(row.id),
          onchange: event => selectRow(row.id, event.target.checked),
        }), ' ', content);
      }
      return i === 0 ? node('th', { scope: 'row' }, content)
        : node('td', { 'data-label': column.label, class: column.css || '' }, node('span', {}, content));
    });
    if (actions) cells.push(node('td', { 'data-label': '操作' }, node('div', { class: 'actions' }, actions(row))));
    return node('tr', {}, cells);
  });
  return node('div', { class: 'table-wrap', tabindex: '0', role: 'region', 'aria-label': title },
    node('table', {}, head, node('tbody', {}, bodies)));
}

function pageHead(title, description, action) {
  return node('div', { class: 'page-head' },
    node('div', {}, node('h1', {}, title), description ? node('p', {}, description) : null),
    action);
}

async function renderDashboard() {
  const reminders = await api('business/reminders');
  const date = new Intl.DateTimeFormat('zh-CN', { dateStyle: 'full', timeZone: 'Asia/Shanghai' }).format(new Date());
  const metrics = ['customers', 'products', 'prices', 'itineraries'].map(key =>
    node('a', { class: 'metric', href: '#' + key },
      node('span', { class: 'metric-top' }, configs[key].title, node('span', { class: 'metric-arrow', 'aria-hidden': 'true' }, '↗')),
      node('strong', {}, String(data[key].length))));
  const productCount = Object.entries(categories).map(([key, name]) => {
    const count = data.products.filter(row => row.category === key).length;
    const width = Math.round(100 * count / Math.max(1, data.products.length));
    return node('li', {}, node('div', { class: 'ratio-label' }, name, node('span', {}, String(count))),
      node('div', { class: 'bar', 'aria-hidden': 'true' }, node('span', { style: '--ratio:' + width + '%; width:var(--ratio)' })));
  });
  const activity = data.itineraries.filter(row => row.workDate <= today()).slice(0, 4).map(row =>
    node('li', {}, node('div', {}, node('strong', {}, row.actualPlace || row.plannedPlace),
      node('small', {}, valueOf(row, configs.itineraries.columns[0]) + (row.actualPlace ? ' · 实际去向' : ' · 计划去向'))),
    node('time', { datetime: row.workDate }, row.workDate.slice(5))));
  return [
    node('section', { class: 'hero' }, node('div', { class: 'rings', 'aria-hidden': 'true' }),
      node('p', { class: 'hero-date' }, date),
      node('h1', {}, '营销工作台'),
      node('div', { class: 'hero-actions' }, node('a', { class: 'button primary', href: '#reports' }, '填报工作周报'),
        node('a', { class: 'button ghost', href: '#prices' }, '查询部门报价'))),
    node('div', { class: 'metrics', 'aria-label': '业务概况' }, metrics),
    node('section', { class: 'business-alert', 'aria-label': '业务提醒' }, reminders.map(item =>
      node('a', { class: 'button ghost', href: '#' + item.page }, item.title + ' · ' + item.count))),
    node('div', { class: 'dashboard-panels' },
      node('section', { class: 'panel' }, node('div', { class: 'panel-head' }, node('h2', {}, '近期人员去向'),
        node('a', { href: '#itineraries' }, '查看看板 →')), activity.length ? node('ul', { class: 'timeline' }, activity)
        : node('p', { class: 'empty' }, '暂无人员去向。')),
      node('section', { class: 'panel' }, node('div', { class: 'panel-head' }, node('h2', {}, '产品分类'),
        node('a', { href: '#products' }, '查看目录 →')), node('ul', { class: 'ratio-list' }, productCount))),
  ];
}

function choices(config) {
  if (config.lookup) return data[config.lookup].map(row => [String(row.id), displayName(config.lookup, row)]);
  return Object.entries(config.values || {});
}

function actionsFor(key, row, base = {}) {
  const actions = [];
  if (configs[key].detail) {
    actions.push(node('a', { class: 'link-button', href: '#' + key + '/' + row.id }, '查看'));
  }
  if (canEdit(key, row)) {
    actions.push(button('编辑', () => openForm(key, row, base), 'link-button'));
    actions.push(button('删除', () => confirmDelete(key + '/' + row.id, rowTitle(key, row)), 'link-button danger-link'));
  }
  return actions;
}

function renderList(key) {
  const cfg = configs[key];
  const records = data[key];
  const target = node('div');
  const count = node('small', { role: 'status' });
  const search = node('input', { type: 'search', placeholder: '输入关键字' });
  const pick = cfg.filter && node('select', {}, node('option', { value: '' }, '全部'),
    choices(cfg.filter).map(([value, label]) => node('option', { value }, label)));
  const day = cfg.dateFilter && node('input', { type: 'date' });
  const transfer = key === 'employees' && session.manager
    ? button('批量调动', () => openTransfer(), 'button ghost', { disabled: activeRecords.size === 0 }) : null;
  const columns = cfg.columns.filter(column => session.manager || key !== 'employees' || column.key !== 'phone');

  function updateTable() {
    const query = search.value.trim().toLocaleLowerCase('zh-CN');
    const filtered = records.filter(row =>
      (!pick || !pick.value || String(row[cfg.filter.key]) === pick.value)
        && (!day || !day.value || row[cfg.dateFilter] === day.value)
        && (!query || columns.some(column => String(valueOf(row, column) ?? '').toLocaleLowerCase('zh-CN').includes(query))));
    count.textContent = filtered.length + ' 条记录';
    target.replaceChildren(table(cfg.title, columns, filtered, row => actionsFor(key, row),
      transfer ? (id, selected) => {
        if (selected) activeRecords.add(id);
        else activeRecords.delete(id);
        transfer.disabled = activeRecords.size === 0;
        transfer.textContent = activeRecords.size ? '批量调动（' + activeRecords.size + '）' : '批量调动';
      } : null));
  }

  search.addEventListener('input', updateTable);
  pick?.addEventListener('change', updateTable);
  day?.addEventListener('change', updateTable);
  updateTable();

  const action = node('div', { class: 'actions' }, transfer,
    button('刷新', () => refresh(), 'button ghost'),
    canCreate(key) ? button('新增' + cfg.unit, () => openForm(key), 'button primary') : null);
  return [
    pageHead(cfg.title, cfg.description, action),
    node('section', { class: 'panel' },
      node('div', { class: 'filter-bar' }, node('label', {}, '搜索', search),
        pick ? node('label', {}, cfg.filter.label, pick) : null,
        day ? node('label', {}, '日期', day) : null, count), target),
  ];
}

function fieldsOutline(config, record) {
  return node('dl', { class: 'outline' }, config.fields.map(field => {
    const value = field.lookup ? valueOf(record, field)
      : (field.values?.[record[field.key]] ?? record[field.key]);
    return node('div', {}, node('dt', {}, field.label), node('dd', { class: 'preserve' }, value == null || value === '' ? '—' : String(value)));
  }));
}

async function renderCustomer(id) {
  const { customer, contacts, references } = await api('customers/' + id + '/details');
  const sections = [['contacts', contacts], ['references', references]].map(([key, rows]) => {
    const cfg = configs[key];
    const base = { customerId: id };
    const content = node('div');
    const renderRows = value => content.replaceChildren(table(cfg.title, cfg.columns,
      value ? rows.filter(row => row.kind === value) : rows, session.manager ? row => actionsFor(key, row, base) : null));
    renderRows('');
    const kind = key === 'references' ? node('label', { class: 'actions' }, '业务类型',
      node('select', { onchange: event => renderRows(event.target.value) }, node('option', { value: '' }, '全部记录'),
        choices(cfg.fields[1]).map(([value, label]) => node('option', { value }, label)))) : null;
    return node('section', { class: 'panel detail-panel' },
      node('div', { class: 'panel-head' }, node('h2', {}, cfg.title),
        node('div', { class: 'actions' }, kind,
          session.manager ? button('新增' + cfg.unit, () => openForm(key, null, base)) : null)), content);
  });
  return [
    node('a', { class: 'back', href: '#customers' }, '← 客户档案'),
    pageHead(customer.name, customer.industry, session.manager ? button('编辑客户', () => openForm('customers', customer)) : null),
    node('section', { class: 'panel' }, node('div', { class: 'panel-head' }, node('h2', {}, '客户资料')),
      fieldsOutline(configs.customers, customer)), await business.customerLinks(id, session, data), sections,
  ];
}

async function renderProduct(id) {
  const product = data.products.find(row => row.id === id);
  if (!product) throw new Error('产品不存在');
  const files = await api('products/' + id + '/attachments');
  const root = 'products/' + id + '/attachments';
  const input = node('input', { type: 'file', name: 'files', multiple: true, required: true });
  const upload = node('form', { class: 'file-upload', onsubmit: async event => {
    event.preventDefault();
    const submit = event.currentTarget.querySelector('button');
    submit.disabled = true;
    try {
      await api(root, { method: 'POST', body: new FormData(event.currentTarget) });
      await refresh('附件已上传');
    } catch (error) {
      notice(error.message, true);
    } finally {
      submit.disabled = false;
    }
  } }, node('label', {}, '选择文件（每个最大 8 MB）', input),
  node('button', { type: 'submit', class: 'button ghost' }, '上传附件'));
  return [
    node('a', { class: 'back', href: '#products' }, '← 产品目录'),
    pageHead(product.name, product.model, session.manager ? button('编辑产品', () => openForm('products', product)) : null),
    node('section', { class: 'panel' }, node('div', { class: 'panel-head' }, node('h2', {}, '设备资料')),
      fieldsOutline(configs.products, product)),
    node('section', { class: 'panel detail-panel' }, node('div', { class: 'panel-head' }, node('h2', {}, '样本及附件')),
      session.manager ? upload : null, files.length ? node('ul', { class: 'files' }, files.map(file =>
        node('li', {}, node('a', { href: '/api/' + root + '/' + file.id }, file.filename),
          session.manager ? button('删除', () => confirmDelete(root + '/' + file.id, file.filename), 'link-button danger-link') : null)))
        : node('p', { class: 'empty' }, '暂无附件。')),
  ];
}

function showFormStatus(text, error = false) {
  formStatus.textContent = text;
  formStatus.hidden = !text;
  formStatus.classList.toggle('error', error);
}

function editor(title, label, onSubmit, destructive = false) {
  document.querySelector('#editor-title').textContent = title;
  formFields.replaceChildren();
  showFormStatus('');
  save.textContent = label;
  save.classList.toggle('danger', destructive);
  save.classList.toggle('primary', !destructive);
  save.disabled = false;
  form.onsubmit = async event => {
    event.preventDefault();
    submitting = true;
    save.disabled = true;
    try {
      const message = await onSubmit(new FormData(form));
      submitting = false;
      dialog.close();
      await refresh(message);
    } catch (error) {
      showFormStatus(error.message, true);
    } finally {
      submitting = false;
      save.disabled = false;
    }
  };
}

function fieldControl(field, value, first) {
  const type = field.type || 'text';
  const options = { name: field.key, required: !!field.required, autofocus: first, disabled: !!field.disabled };
  let input;
  if (type === 'select') {
    input = node('select', options, node('option', { value: '' }, '请选择'),
      choices(field).map(([choice, label]) => node('option', { value: choice }, label)));
  } else if (type === 'textarea') {
    input = node('textarea', { ...options, maxlength: field.max, rows: '3' });
  } else if (type === 'number') {
    input = node('input', { ...options, type, min: 0, max: field.max, step: field.step });
  } else {
    input = node('input', { ...options, type, maxlength: type === 'text' ? field.max : null,
      max: field.key === 'birthday' ? today() : null });
  }
  input.value = value ?? '';
  return node('label', { class: type === 'textarea' ? 'wide' : '' }, field.label, input);
}

function openForm(key, row, base = {}) {
  const cfg = configs[key];
  const fields = cfg.fields.map(field => key === 'prices' && !session.manager && field.key === 'department'
    ? { ...field, disabled: true, defaultValue: session.department } : field);
  editor((row ? '编辑' : '新增') + cfg.unit, '保存', async values => {
    const payload = { ...base };
    for (const field of fields) {
      const raw = field.disabled ? field.defaultValue : values.get(field.key)?.trim();
      if (field.required && !raw) throw new Error('请填写' + field.label);
      payload[field.key] = raw ? (field.numeric ? Number(raw) : raw) : null;
    }
    if (row) payload.version = row.version;
    await api(key + (row ? '/' + row.id : ''), { method: row ? 'PUT' : 'POST', body: payload });
    return '已保存' + cfg.unit;
  });
  fields.forEach((field, i) => {
    const fallback = typeof field.defaultValue === 'function' ? field.defaultValue() : field.defaultValue;
    formFields.append(fieldControl(field, row?.[field.key] ?? fallback, i === 0));
  });
  if (key === 'reports') {
    const ai = button('生成周报草稿', () => generateDraft(ai), 'button ai-action wide');
    formFields.append(ai);
  }
  dialog.showModal();
}

async function generateDraft(button) {
  const { weekStart, summary, nextPlan } = form.elements;
  if (!weekStart.reportValidity()) return;
  const action = new AbortController();
  pendingModel = action;
  button.disabled = true;
  save.disabled = true;
  [weekStart, summary, nextPlan].forEach(field => { field.readOnly = true; });
  showFormStatus('正在根据本人本周去向及输入要点生成草稿…');

  try {
    const result = await api('reports/draft', {
      method: 'POST', signal: action.signal,
      body: { weekStart: weekStart.value, summary: summary.value, nextPlan: nextPlan.value },
    });
    if (action.signal.aborted || !dialog.open) return;
    summary.value = result.summary;
    nextPlan.value = result.nextPlan;
    showFormStatus('已由 ' + result.model + ' 生成草稿。请核对事实并编辑后保存。');
  } catch (error) {
    if (!action.signal.aborted) showFormStatus(error.message, true);
  } finally {
    if (pendingModel === action) {
      pendingModel = null;
      [weekStart, summary, nextPlan].forEach(field => { field.readOnly = false; });
      button.disabled = false;
      save.disabled = false;
    }
  }
}

function openTransfer() {
  const ids = [...activeRecords];
  editor('批量调动营销人员', '确认调动', async values => {
    await api('employees/transfer', { method: 'POST', body: { employeeIds: ids, regionId: Number(values.get('regionId')) } });
    activeRecords.clear();
    return '已调动 ' + ids.length + ' 名营销人员';
  });
  const names = data.employees.filter(e => ids.includes(e.id)).map(e => e.name).join('、');
  const field = { key: 'regionId', label: '目标片区', type: 'select', lookup: 'regions', required: true };
  formFields.append(node('p', { class: 'muted wide' }, '已选人员：' + names), fieldControl(field, '', true));
  dialog.showModal();
}

function confirmDelete(path, title) {
  editor('确认删除', '删除记录', async () => {
    await api(path, { method: 'DELETE' });
    if (path.startsWith('employees/')) activeRecords.delete(Number(path.split('/')[1]));
    return '记录已删除';
  }, true);
  formFields.append(node('p', { class: 'muted wide' }, '确定删除「' + title + '」？'));
  const cancel = document.querySelector('#cancel-editor');
  cancel.autofocus = true;
  dialog.showModal();
  cancel.autofocus = false;
}

function closeEditor() {
  if (!submitting) dialog.close();
}

dialog.addEventListener('cancel', event => {
  if (submitting) event.preventDefault();
});
dialog.addEventListener('close', () => {
  pendingModel?.abort();
  pendingModel = null;
});
document.querySelector('#cancel-editor').addEventListener('click', closeEditor);
document.querySelector('#close-editor').addEventListener('click', closeEditor);
document.querySelector('.skip').addEventListener('click', event => {
  event.preventDefault();
  main.focus();
});

const business = installBusiness({ node, button, api, table, pageHead, editor, formFields, dialog, notice, refresh });

async function renderRoute() {
  const token = ++routeRender;
  const [page, id, detailId] = location.hash.slice(1).split('/');
  const key = Object.hasOwn(pageTitles, page) ? page : 'dashboard';
  const nav = document.querySelectorAll('nav [data-page]');
  for (const link of nav) {
    if (link.dataset.page === key) link.setAttribute('aria-current', 'page');
    else link.removeAttribute('aria-current');
  }
  document.querySelector('#breadcrumb').textContent = key === 'dashboard' ? '营销工作台' : '营销工作台 / ' + pageTitles[key];
  try {
    const view = key === 'dashboard' ? await renderDashboard()
      : Object.hasOwn(businessPages, key) ? await business.render(key, id, detailId, session, data)
      : id && key === 'customers' ? await renderCustomer(Number(id))
      : id && key === 'products' ? await renderProduct(Number(id))
      : renderList(key);
    if (token === routeRender) main.replaceChildren(...view.flat().filter(element => element != null));
  } catch (error) {
    if (token === routeRender) main.replaceChildren(pageHead(pageTitles[key], error.message), node('a', { href: '#' + key }, '返回列表'));
  } finally {
    main.removeAttribute('aria-busy');
  }
}

window.addEventListener('hashchange', () => {
  if (!session) return;
  activeRecords.clear();
  closeEditor();
  window.scrollTo(0, 0);
  renderRoute();
});

(async () => {
  try {
    csrf = await api('csrf');
    const logoutToken = document.querySelector('#logout-csrf');
    logoutToken.name = csrf.parameter;
    logoutToken.value = csrf.token;
    await loadData();
    await renderRoute();
  } catch (error) {
    main.removeAttribute('aria-busy');
    main.replaceChildren(pageHead('工作台暂时无法打开', error.message,
      button('重新加载', () => location.reload(), 'button primary')));
  }
})();
