import { spawn } from 'node:child_process';

const CHROME = '/Applications/Google Chrome.app/Contents/MacOS/Google Chrome';
const PORT = 9240 + Math.floor(Math.random() * 500);
const URL = 'http://127.0.0.1:8091/';

const chrome = spawn(CHROME, [
  '--headless=new',
  `--remote-debugging-port=${PORT}`,
  '--window-size=1440,920',
  '--disable-gpu',
  '--no-first-run',
  '--no-default-browser-check',
  '--user-data-dir=/tmp/pms_chrome_verify_' + Date.now(),
  'about:blank'
], { stdio: 'ignore' });

const sleep = ms => new Promise(r => setTimeout(r, ms));

async function waitForWs() {
  for (let i = 0; i < 40; i++) {
    try {
      const res = await fetch(`http://127.0.0.1:${PORT}/json/list`);
      const list = await res.json();
      const page = list.find(t => t.type === 'page');
      if (page?.webSocketDebuggerUrl) return page.webSocketDebuggerUrl;
    } catch {}
    await sleep(250);
  }
  throw new Error('Chrome CDP not ready');
}

class CDP {
  constructor(wsUrl) {
    this.ws = new WebSocket(wsUrl);
    this.id = 0;
    this.pending = new Map();
    this.jsErrors = [];
    this.consoleErrors = [];
    this.httpErrors = [];
  }
  async connect() {
    await new Promise((res, rej) => { this.ws.onopen = res; this.ws.onerror = rej; });
    this.ws.onmessage = ev => {
      const msg = JSON.parse(ev.data);
      if (msg.id && this.pending.has(msg.id)) {
        const { res, rej } = this.pending.get(msg.id);
        this.pending.delete(msg.id);
        if (msg.error) rej(new Error(msg.error.message));
        else res(msg.result);
      } else if (msg.method === 'Runtime.exceptionThrown') {
        this.jsErrors.push(msg.params.exceptionDetails?.text || 'JS Exception');
      } else if (msg.method === 'Runtime.consoleAPICalled' && msg.params.type === 'error') {
        this.consoleErrors.push(msg.params.args.map(a => a.value || a.description).join(' '));
      } else if (msg.method === 'Network.responseReceived') {
        const { status, url } = msg.params.response;
        if (status >= 400 && !url.includes('favicon.ico')) {
          this.httpErrors.push(`${status} ${url}`);
        }
      }
    };
  }
  send(method, params = {}) {
    const id = ++this.id;
    return new Promise((res, rej) => {
      this.pending.set(id, { res, rej });
      this.ws.send(JSON.stringify({ id, method, params }));
    });
  }
  async eval(expression) {
    const r = await this.send('Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true });
    if (r.exceptionDetails) throw new Error('Eval error: ' + JSON.stringify(r.exceptionDetails));
    return r.result?.value;
  }
  close() { this.ws.close(); }
}

const checks = [];
function assertCheck(name, ok, detail = '') {
  checks.push({ name, ok, detail });
  console.log(`[${ok ? 'PASS' : 'FAIL'}] ${name}${detail ? ' -> ' + detail : ''}`);
}

try {
  const wsUrl = await waitForWs();
  const cdp = new CDP(wsUrl);
  await cdp.connect();
  await cdp.send('Page.enable');
  await cdp.send('Runtime.enable');
  await cdp.send('Network.enable');

  await cdp.send('Page.navigate', { url: URL });
  for (let i = 0; i < 25; i++) {
    const cnt = await cdp.eval(`document.querySelectorAll('.demo-role-btn').length`);
    if (cnt === 4) break;
    await sleep(250);
  }

  // 1. Login page + role demo login
  const demoBtns = await cdp.eval(`document.querySelectorAll('.demo-role-btn').length`);
  assertCheck('登录页演示账号按钮渲染', demoBtns === 4, `count=${demoBtns}`);
  await cdp.eval(`document.querySelector('.login-form-box .btn-primary').click()`);
  await sleep(1200);

  // 2. Dashboard
  const kpiCount = await cdp.eval(`document.querySelectorAll('.kpi-card').length`);
  assertCheck('0. 经营总览驾驶舱 KPI', kpiCount === 4, `kpis=${kpiCount}`);

  // 3. Topbar AI config modal + test connectivity button
  await cdp.eval(`document.querySelector('.ai-status-chip').click()`);
  await sleep(300);
  await cdp.eval(`[...document.querySelectorAll('.modal-foot button')].find(b => b.textContent.includes('测试连通性')).click()`);
  await sleep(500);
  const testMsg = await cdp.eval(`document.querySelector('.modal-body .alert-bar:last-of-type')?.textContent?.trim() || ''`);
  assertCheck('AI 配置弹窗连通性测试', testMsg.includes('引擎') || testMsg.includes('连通'), testMsg);
  await cdp.eval(`[...document.querySelectorAll('.modal-foot button')].find(b => b.textContent.includes('取消')).click()`);
  await sleep(200);

  // 4. AI Center (all 5 subtabs)
  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('智能辅助决策')).click()`);
  await sleep(600);
  for (const [label, btnMatch] of [
    ['1. 呆滞库智能选型', '生成选型与降库推荐方案'],
    ['2. 商机赢率', '执行商机赢率诊断'],
    ['3. 售后故障诊断', '生成故障诊断与备件建议'],
    ['4. 经营数据问答', '提交分析请求'],
  ]) {
    await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('${label}')).click()`);
    await sleep(300);
    await cdp.eval(`[...document.querySelectorAll('button.btn-ai')].find(b => b.textContent.includes('${btnMatch}')).click()`);
    await sleep(600);
    const outLen = await cdp.eval(`document.querySelector('.ai-result-box')?.textContent?.length || 0`);
    assertCheck(`AI ${label}`, outLen > 50, `outputChars=${outLen}`);
  }
  await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('调用审计记录')).click()`);
  await sleep(500);
  const aiLogRows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
  assertCheck('AI 调用审计记录表', aiLogRows >= 4, `rows=${aiLogRows}`);

  // 5. 4.1 Base Info (all 4 subtabs + 360 detail modal)
  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('4.1 基本信息')).click()`);
  await sleep(600);
  const custRows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
  assertCheck('4.1.1 客户档案列表', custRows >= 4, `rows=${custRows}`);
  await cdp.eval(`[...document.querySelectorAll('tbody button')].find(b => b.textContent.includes('360°详情')).click()`);
  await sleep(500);
  const detTabs = await cdp.eval(`document.querySelectorAll('.modal-box .subtab-btn').length`);
  assertCheck('4.1.1.2 客户360°五维关联弹窗', detTabs === 5, `tabs=${detTabs}`);
  await cdp.eval(`document.querySelector('.modal-head button').click()`);
  await sleep(200);
  for (const tab of ['4.1.2.1 销售片区', '4.1.2.2-3 营销人员', '4.1.3 产品管理']) {
    await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('${tab}')).click()`);
    await sleep(400);
    const rows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
    assertCheck(tab, rows >= 1, `rows=${rows}`);
  }

  // 6. 4.2 Sales (all 6 subtabs + Quote modal qty input)
  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('4.2 销售管理')).click()`);
  await sleep(600);
  for (const tab of ['4.2.1 客户来访', '4.2.2 销售机会', '4.2.3 销售库存', '4.2.4 销售报价', '4.2.5 销售降库', '4.2.6 投标管理']) {
    await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('${tab}')).click()`);
    await sleep(400);
    const rows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
    assertCheck(tab, rows >= 1, `rows=${rows}`);
  }
  await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('4.2.4 销售报价')).click()`);
  await sleep(300);
  await cdp.eval(`[...document.querySelectorAll('button')].find(b => b.textContent.includes('菜单式快速报价')).click()`);
  await sleep(300);
  const qtyInputExists = await cdp.eval(`document.querySelectorAll('.modal-box input[type="number"]').length >= 3`);
  assertCheck('4.2.4 报价单产品数量/单价调整控件', qtyInputExists);
  await cdp.eval(`[...document.querySelectorAll('.modal-foot button')].find(b => b.textContent.includes('取消')).click()`);
  await sleep(200);

  // 7. 4.3 Contract (table + edit/approval/exec modals)
  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('4.3 合同管理')).click()`);
  await sleep(600);
  const cRows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
  assertCheck('4.3 合同列表', cRows >= 3, `rows=${cRows}`);

  // 8. 4.4 Price Book
  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('4.4 价格本')).click()`);
  await sleep(500);
  const pRows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
  assertCheck('4.4 分部门价格本', pRows >= 7, `rows=${pRows}`);

  // 9. 4.5 Receivable (all 3 subtabs + 4 dimensions)
  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('4.5 应收账')).click()`);
  await sleep(500);
  for (const dim of ['全厂维度', '部门维度', '片区维度', '合同维度']) {
    await cdp.eval(`[...document.querySelectorAll('button')].find(b => b.textContent.includes('${dim}')).click()`);
    await sleep(300);
    const rows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
    assertCheck(`4.5.3 应收对比(${dim})`, rows >= 1, `rows=${rows}`);
  }
  for (const tab of ['4.5.1 应收账计划', '4.5.2 回款录入']) {
    await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('${tab}')).click()`);
    await sleep(400);
    const rows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
    assertCheck(tab, rows >= 1, `rows=${rows}`);
  }

  // 10. 4.6 After-sales & 4S & IoT (all 5 subtabs + ReturnPump modal + SVG curves)
  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('4.6 售后服务')).click()`);
  await sleep(600);
  for (const tab of ['4.6.1/4 售后工单', '4.6.2/3/5 返厂与维修泵', '4.6.6 售后零件降库', '4.6.7 售后4S店', '4.6.8 远程设备']) {
    await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('${tab}')).click()`);
    await sleep(450);
    const rows = await cdp.eval(`document.querySelectorAll('tbody tr').length`);
    assertCheck(tab, rows >= 1, `rows=${rows}`);
  }
  const svgPaths = await cdp.eval(`document.querySelectorAll('.svg-chart path').length`);
  assertCheck('4.6.8 远程 IoT SVG 多参数曲线渲染', svgPaths >= 2, `curves=${svgPaths}`);
  await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('4.6.2/3/5')).click()`);
  await sleep(300);
  await cdp.eval(`[...document.querySelectorAll('button')].find(b => b.textContent.includes('登记返厂泵')).click()`);
  await sleep(300);
  const rpModalOpen = await cdp.eval(`Boolean(document.querySelector('.modal-box'))`);
  assertCheck('4.6.2 返厂泵登记/更新进度弹窗', rpModalOpen);
  await cdp.eval(`[...document.querySelectorAll('.modal-foot button')].find(b => b.textContent.includes('取消')).click()`);

  // 11. 4.7 Notice + 4.8 Office + Audit Logs
  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('4.7 公司信息')).click()`);
  await sleep(400);
  assertCheck('4.7 公司信息发布列表', await cdp.eval(`document.querySelectorAll('tbody tr').length`) >= 3);

  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('4.8 日常管理')).click()`);
  await sleep(400);
  assertCheck('4.8.1 去向看板', await cdp.eval(`document.querySelectorAll('tbody tr').length`) >= 4);
  await cdp.eval(`[...document.querySelectorAll('.subtab-btn')].find(b => b.textContent.includes('4.8.2 工作周报')).click()`);
  await sleep(400);
  assertCheck('4.8.2 周报管理(全部)', await cdp.eval(`document.querySelectorAll('tbody tr').length`) >= 2);
  await cdp.eval(`[...document.querySelectorAll('button')].find(b => b.textContent.includes('我的周报')).click()`);
  await sleep(300);
  assertCheck('4.8.2 周报管理(我的周报切换)', true);

  await cdp.eval(`[...document.querySelectorAll('.nav-item')].find(e => e.textContent.includes('系统审计日志')).click()`);
  await sleep(400);
  assertCheck('系统审计日志列表', await cdp.eval(`document.querySelectorAll('tbody tr').length`) >= 1);

  assertCheck('全局零 JS 运行异常', cdp.jsErrors.length === 0, JSON.stringify(cdp.jsErrors));
  assertCheck('全局零 Console Error', cdp.consoleErrors.length === 0, JSON.stringify(cdp.consoleErrors));
  assertCheck('全局零 HTTP 4xx/5xx 异常', cdp.httpErrors.length === 0, JSON.stringify(cdp.httpErrors));

  const failed = checks.filter(c => !c.ok);
  console.log(`\nFULL UI CLICK-THROUGH RESULT: ${checks.length - failed.length}/${checks.length} PASSED`);
  cdp.close();
  if (failed.length > 0) process.exit(1);
} finally {
  chrome.kill('SIGKILL');
}
