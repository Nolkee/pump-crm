#!/usr/bin/env python3
"""全模块端到端接口联调测试（覆盖 4.1-4.8 与 AI 4大场景）"""
import json, sys, requests

BASE = "http://127.0.0.1:8090/api"
S = requests.Session()
S.trust_env = False

def check(name, cond, detail=""):
    status = "PASS" if cond else "FAIL"
    print(f"[{status}] {name}" + (f" -> {detail}" if detail else ""))
    if not cond:
        sys.exit(1)

# 1. Health & Auth
r = S.get(f"{BASE}/health").json()
check("健康检查 /api/health", r["code"] == 200 and r["data"]["status"] == "UP")

r_unauth = S.get(f"{BASE}/base/customers")
check("未登录拦截 (401)", r_unauth.status_code == 401)

login = S.post(f"{BASE}/auth/login", json={"username": "admin", "password": "123456"}).json()
check("管理员登录", login["code"] == 200 and bool(login["data"]["token"]))
H = {"X-Auth-Token": login["data"]["token"]}

# 2. Dashboard
dash = S.get(f"{BASE}/dashboard/summary", headers=H).json()
check("驾驶舱汇总指标", dash["code"] == 200 and dash["data"]["customerCount"] >= 4, f"客户={dash['data']['customerCount']}, 合同额={dash['data']['contractTotal']}")

# 3. 4.1 基本信息管理
dup = S.post(f"{BASE}/base/customers", headers=H, json={"customerName": "华能重庆珞璜发电有限责任公司"}).json()
check("4.1.1 客户名称唯一性拦截", dup["code"] == 400, dup["message"])

det = S.get(f"{BASE}/base/customers/1/detail", headers=H).json()
check("4.1.1.2 客户360度五维关联", det["code"] == 200 and len(det["data"]["contacts"]) >= 2 and len(det["data"]["contracts"]) >= 1)

regions = S.get(f"{BASE}/base/regions", headers=H).json()
check("4.1.2 销售片区查询", regions["code"] == 200 and len(regions["data"]) >= 4)

prods = S.get(f"{BASE}/base/products", headers=H).json()
check("4.1.3 产品目录(单体/备件/成套)", prods["code"] == 200 and len(prods["data"]) >= 8)

# 4. 4.2 销售管理
stag = S.get(f"{BASE}/base/products/stagnant", headers=H, params={"minCaliber": 120, "material": "316L"}).json()
check("4.2.5 呆滞库7维参数筛选", stag["code"] == 200 and len(stag["data"]) >= 1, f"命中 {len(stag['data'])} 款")

opps = S.get(f"{BASE}/sales/opportunities", headers=H).json()
check("4.2.2 销售机会列表", opps["code"] == 200 and len(opps["data"]) >= 4)

# 5. 4.3 合同 & 4.4 价格本 & 4.5 应收账
contracts = S.get(f"{BASE}/contracts", headers=H).json()
check("4.3 合同列表与执行进度", contracts["code"] == 200 and len(contracts["data"]) >= 3)

prices = S.get(f"{BASE}/price-book", headers=H, params={"department": "外贸处"}).json()
check("4.4 分部门独立价格本", prices["code"] == 200 and len(prices["data"]) >= 2)

ana = S.get(f"{BASE}/receivables/analytics", headers=H, params={"dimension": "DEPT"}).json()
check("4.5.3 应收账提醒与多维对比", ana["code"] == 200 and len(ana["data"]["reminders"]) >= 1 and len(ana["data"]["rows"]) >= 2)

# 6. 4.6 售后 & 4S & 远程IoT
tickets = S.get(f"{BASE}/service/tickets", headers=H).json()
check("4.6.1 售后服务工单", tickets["code"] == 200 and len(tickets["data"]) >= 2)

iot = S.get(f"{BASE}/service/iot/analytics", headers=H).json()
check("4.6.8 远程IoT监视与报警报表", iot["code"] == 200 and len(iot["data"]["configs"]) >= 5 and len(iot["data"]["alarms"]) >= 1)

# 7. 4.7 公告 & 4.8 日常管理
notices = S.get(f"{BASE}/office/notices", headers=H).json()
check("4.7 公司信息发布", notices["code"] == 200 and len(notices["data"]) >= 3)

wb = S.get(f"{BASE}/office/whereabouts", headers=H).json()
wr = S.get(f"{BASE}/office/weekly-reports", headers=H).json()
check("4.8 日常去向与周报", wb["code"] == 200 and wr["code"] == 200 and len(wb["data"]) >= 4 and len(wr["data"]) >= 2)

# 8. AI 四大智能场景
ai1 = S.post(f"{BASE}/ai/clearance-match", headers=H, json={"flowRate": 260, "head": 125, "motorPower": 110, "caliber": 150, "material": "316L"}).json()
check("AI 场景1：呆滞库智能选型降库", ai1["code"] == 200 and len(ai1["data"]["candidates"]) >= 1, f"Top1={ai1['data']['candidates'][0]['modelCode']}({ai1['data']['candidates'][0]['matchScore']}%)")

ai2 = S.post(f"{BASE}/ai/opportunity-diagnose", headers=H, json={"opportunityId": 1}).json()
check("AI 场景2：商机赢率诊断", ai2["code"] == 200 and ai2["data"]["winScore"] >= 50, f"赢率={ai2['data']['winScore']}%")

ai3 = S.post(f"{BASE}/ai/fault-diagnose", headers=H, json={"equipmentModel": "ZA150-315-316L", "symptom": "驱动端轴承过热振动大"}).json()
check("AI 场景3：售后故障诊断与4S匹配", ai3["code"] == 200 and len(ai3["data"]["matchedExperiences"]) >= 1)

ai4 = S.post(f"{BASE}/ai/copilot", headers=H, json={"question": "总结逾期回款与呆滞降库情况"}).json()
check("AI 场景4：经营分析 Copilot", ai4["code"] == 200 and "逾期" in ai4["data"]["answer"])

print("\nALL 18 LIVE END-TO-END CHECKS PASSED!")
