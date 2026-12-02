const assert = require('node:assert/strict');
const { mkdir } = require('node:fs/promises');
const path = require('node:path');
const { chromium } = require(process.env.PLAYWRIGHT_MODULE || 'playwright');

const baseURL = process.env.TEST_URL || 'http://127.0.0.1:18081';
const capture = process.env.CAPTURE_DIR;
const password = process.env.APP_DEMO_PASSWORD || 'CjuDemo2026!';

async function signIn(page, name) {
  await page.goto(baseURL);
  await page.getByLabel('用户名').fill(name);
  await page.getByLabel('密码').fill(password);
  await page.getByRole('button', { name: '登录' }).click();
  await page.locator('main h1', { hasText: '营销工作台' }).waitFor();
}

async function open(page, title) {
  await page.getByRole('navigation').getByRole('link', { name: title, exact: true }).click();
  await page.locator('main h1', { hasText: title }).waitFor();
}

async function snapshot(page, name) {
  if (capture) await page.screenshot({ path: path.join(capture, name + '.png'), fullPage: true, animations: 'disabled' });
}

async function request(page, method, url, input, code, multipart) {
  const csrf = await (await page.request.get('/api/csrf')).json();
  const response = await page.request.fetch('/api/' + url, {
    method, headers: { [csrf.header]: csrf.token }, data: input, multipart,
  });
  const body = await response.text();
  assert.equal(response.status(), code, url + ': ' + body);
  return response;
}

async function main() {
  if (capture) await mkdir(capture, { recursive: true });
  const browser = await chromium.launch({
    executablePath: process.env.CHROME_BINARY, headless: true,
  });
  const managerContext = await browser.newContext({ baseURL, viewport: { width: 1320, height: 820 }, locale: 'zh-CN' });
  const page = await managerContext.newPage();
  const failures = [];
  page.on('pageerror', error => failures.push(error.message));
  try {
    const anonymous = await page.request.get('/api/customers');
    assert.equal(anonymous.status(), 401);
    await signIn(page, 'manager');
    await snapshot(page, '01-dashboard');
    console.log('PASS login and dashboard');

    await open(page, '客户档案');
    await page.getByLabel('搜索').fill('嘉陵水务');
    assert.equal(await page.locator('tbody tr').count(), 1);
    await page.getByRole('link', { name: '查看', exact: true }).click();
    await page.getByRole('heading', { name: '嘉陵水务（演示）' }).waitFor();
    await page.getByText('王工', { exact: true }).waitFor();
    for (const title of ['二期泵站改造', '一期泵站备件供货', '补充安装调试资料', '参观成套装配现场']) {
      await page.getByText(title, { exact: true }).waitFor();
    }
    await snapshot(page, '02-customer');
    await page.getByLabel('业务类型').selectOption('CONTRACT');
    assert.equal(await page.getByText('二期泵站改造', { exact: true }).count(), 0);
    await page.getByLabel('业务类型').selectOption('');
    const regions = await (await page.request.get('/api/regions')).json();
    const region = regions.find(row => row.code === 'SW-01');
    const account = { name: ' 嘉陵水务（演示） ', regionId: region.id, industry: '水务', buyerType: '工程总包' };
    await request(page, 'POST', 'customers', account, 409);
    const addedCustomer = await (await request(page, 'POST', 'customers', { ...account, name: '验收客户' }, 201)).json();
    await request(page, 'DELETE', 'customers/' + addedCustomer.id, undefined, 204);
    const csrf = await (await page.request.get('/api/csrf')).json();
    const concurrent = await Promise.all(['Race-Check', 'race-check'].map(name => page.request.post('/api/customers', {
      headers: { [csrf.header]: csrf.token }, data: { ...account, name },
    })));
    assert.deepEqual(concurrent.map(res => res.status()).sort(), [201, 409]);
    const accepted = await concurrent.find(res => res.ok()).json();
    await request(page, 'DELETE', 'customers/' + accepted.id, undefined, 204);
    console.log('PASS customer uniqueness and related records');

    await open(page, '营销人员');
    const first = page.getByRole('checkbox', { name: '选择 罗静' });
    const second = page.getByRole('checkbox', { name: '选择 林晓' });
    await first.check();
    await second.check();
    await page.getByRole('button', { name: '批量调动（2）' }).click();
    await page.getByLabel('目标片区').selectOption({ label: '西南片区' });
    await snapshot(page, '03-transfer');
    await page.getByRole('button', { name: '确认调动' }).click();
    await page.getByRole('status').getByText('已调动 2 名营销人员').waitFor();
    const staff = await (await page.request.get('/api/employees')).json();
    assert.ok(staff.filter(e => ['S001','S002'].includes(e.code)).every(e => e.regionId === region.id));
    const east = regions.find(row => row.code === 'EC-01');
    const restored = await request(page, 'POST', 'employees/transfer',
      { employeeIds: [staff.find(e => e.code === 'S002').id], regionId: east.id }, 200);
    assert.equal((await restored.json())[0].regionId, east.id);
    console.log('PASS batch region transfer');

    await open(page, '产品目录');
    await page.getByLabel('产品分类').selectOption('PUMP');
    assert.equal(await page.locator('tbody tr').count(), 2);
    await page.locator('tbody tr').filter({ hasText: 'CP-80' }).getByRole('link', { name: '查看' }).click();
    await page.getByRole('heading', { name: '卧式离心泵', exact: true }).waitFor();
    const products = await (await page.request.get('/api/products')).json();
    const product = products.find(row => row.model === 'CP-80');
    await page.locator('input[type=file]').setInputFiles([
      { name: 'CP-80 选型说明.txt', mimeType: 'text/plain', buffer: Buffer.from('演示选型说明') },
      { name: 'CP-80 参数表.txt', mimeType: 'text/plain', buffer: Buffer.from('额定流量 80 m³/h') },
    ]);
    await page.getByRole('button', { name: '上传附件' }).click();
    await page.getByRole('link', { name: 'CP-80 参数表.txt' }).waitFor();
    await snapshot(page, '04-product');
    const files = await (await page.request.get('/api/products/' + product.id + '/attachments')).json();
    assert.equal(files.length, 2);
    const download = await page.request.get('/api/products/' + product.id + '/attachments/' + files[1].id);
    assert.equal(await download.text(), '额定流量 80 m³/h');
    const batch = new FormData();
    batch.append('files', new Blob(['first file'], { type: 'text/plain' }), '事务验证.txt');
    batch.append('files', new Blob([], { type: 'text/plain' }), '空附件.txt');
    const rejected = await request(page, 'POST', 'products/' + product.id + '/attachments', undefined, 400, batch);
    assert.match(await rejected.text(), /附件为空/);
    assert.equal((await (await page.request.get('/api/products/' + product.id + '/attachments')).json()).length, 2);
    for (const f of files) await request(page, 'DELETE', 'products/' + product.id + '/attachments/' + f.id, undefined, 204);
    console.log('PASS product attachments and transactional rollback');

    await open(page, '部门价格本');
    await page.getByLabel('搜索').fill('CP-80');
    assert.equal(await page.locator('tbody tr').count(), 3);
    await snapshot(page, '05-prices');
    const priceRows = await (await page.request.get('/api/prices')).json();
    const salesPrice = priceRows.find(row => row.productId === product.id && row.department === 'SALES');
    assert.equal(await (await request(page, 'POST', 'prices', salesPrice, 409)).status(), 409);
    const editable = await (await request(page, 'POST', 'prices',
      { productId: products.find(p => p.model === 'IM-80').id, department: 'SALES', unitPrice: 1279.9 }, 201)).json();
    const updated = await (await request(page, 'PUT', 'prices/' + editable.id, { ...editable, unitPrice: 1280 }, 200)).json();
    assert.equal(updated.unitPrice, 1280);
    await request(page, 'PUT', 'prices/' + editable.id, editable, 409);
    await request(page, 'DELETE', 'prices/' + editable.id, undefined, 204);
    const staffContext = await browser.newContext({ baseURL, viewport: { width: 390, height: 844 }, isMobile: true, deviceScaleFactor: 1, hasTouch: true });
    const salesPage = await staffContext.newPage();
    salesPage.on('pageerror', error => failures.push(error.message));
    await signIn(salesPage, 'sales');
    const scopedPrices = await (await salesPage.request.get('/api/prices')).json();
    assert.ok(scopedPrices.length && scopedPrices.every(p => p.department === 'SALES'));
    await request(salesPage, 'PUT', 'prices/' + salesPrice.id, { ...salesPrice, department: 'EXPORT' }, 403);
    const exportPrice = priceRows.find(row => row.department === 'EXPORT');
    await request(salesPage, 'DELETE', 'prices/' + exportPrice.id, undefined, 403);
    await open(salesPage, '部门价格本');
    const fits = await salesPage.evaluate(() => document.documentElement.scrollWidth <= innerWidth + 1);
    assert.ok(fits, 'Mobile price view must fit viewport');
    await snapshot(salesPage, '09-mobile');
    console.log('PASS price CRUD, version conflicts, department isolation and mobile layout');

    await open(page, '去向看板');
    await snapshot(page, '06-itineraries');
    const schedule = await (await page.request.get('/api/itineraries')).json();
    const managerId = staff.find(e => e.code === 'M001').id;
    const managerItinerary = schedule.find(row => row.employeeId === managerId);
    await request(salesPage, 'PUT', 'itineraries/' + managerItinerary.id, managerItinerary, 403);
    const planned = { employeeId: managerId, workDate: '2030-01-02', plannedPlace: '测试去向' };
    const inserted = await (await request(salesPage, 'POST', 'itineraries', planned, 201)).json();
    assert.notEqual(inserted.employeeId, managerId);
    const checked = await (await request(salesPage, 'PUT', 'itineraries/' + inserted.id,
      { ...inserted, actualPlace: '测试实际地点' }, 200)).json();
    assert.equal(checked.actualPlace, '测试实际地点');
    await request(salesPage, 'DELETE', 'itineraries/' + inserted.id, undefined, 204);
    console.log('PASS itinerary ownership and plan/actual changes');

    await open(page, '工作周报');
    const allReports = await (await page.request.get('/api/reports')).json();
    const staffReports = await (await salesPage.request.get('/api/reports')).json();
    assert.ok(allReports.length > staffReports.length);
    await request(salesPage, 'DELETE', 'reports/' + allReports.find(r => r.employeeId === managerId).id, undefined, 403);
    await request(page, 'POST', 'reports/draft', { weekStart: '2026-12-01', summary: '测试' }, 400);
    await page.getByRole('button', { name: '新增周报' }).click();
    const stateBeforeDraft = (await (await page.request.get('/api/reports')).json()).length;
    await page.getByLabel('本周工作总结').fill('已整理二期泵站工况记录，等待客户确认流量参数。');
    await page.getByLabel('下周工作计划').fill('联系客户确认流量参数，核对机组交货周期。');
    if (process.env.TEST_REAL_MODEL !== 'false') {
      await page.getByRole('button', { name: '生成周报草稿' }).click();
      await page.getByText(/已由 .* 生成草稿/).waitFor({ timeout: 110000 });
      const draft = await page.getByLabel('本周工作总结').inputValue();
      assert.ok(draft.length > 0);
      assert.equal((await (await page.request.get('/api/reports')).json()).length, stateBeforeDraft);
      console.log('PASS real Ollama draft: ' + draft.replace(/\s+/g, ' ').slice(0, 130));
      await snapshot(page, '07-ai-draft');
    }
    await page.getByRole('button', { name: '保存', exact: true }).click();
    await page.getByText('已保存周报', { exact: true }).waitFor();
    const after = await (await page.request.get('/api/reports')).json();
    const saved = after.find(r => r.employeeId === managerId && r.weekStart !== allReports[0].weekStart);
    assert.ok(saved);
    await page.locator('tbody tr').filter({ hasText: saved.weekStart }).waitFor();
    await snapshot(page, '08-report-saved');
    await request(page, 'POST', 'reports', saved, 409);
    await request(page, 'DELETE', 'reports/' + saved.id, undefined, 204);
    await page.getByRole('button', { name: '退出' }).click();
    await page.getByRole('heading', { name: '登录工作台' }).waitFor();
    assert.equal((await page.request.get('/api/session')).status(), 401);
    assert.deepEqual(failures, []);
    console.log('PASS report permissions, confirmation, duplicate prevention and sign-out');
  } finally {
    await browser.close();
  }
}

main().catch(error => { console.error(error); process.exitCode = 1; });
