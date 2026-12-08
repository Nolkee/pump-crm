-- MySQL dump 10.13  Distrib 9.6.0, for macos15.7 (arm64)
--
-- Host: 127.0.0.1    Database: pump_marketing_2026
-- ------------------------------------------------------
-- Server version	9.6.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ '3f3ab37a-f2fe-11f1-9f6f-d25a4a662171:1-180';

--
-- Dumping data for table `pms_ai_chat_log`
--

LOCK TABLES `pms_ai_chat_log` WRITE;
/*!40000 ALTER TABLE `pms_ai_chat_log` DISABLE KEYS */;
INSERT INTO `pms_ai_chat_log` VALUES (1,'2026-12-08 19:56:07.527993',5,'FALLBACK','CQPump-Local-Domain-Engine-v1','客户工况需求：流量=260.0m3/h，扬程=125.0m，功率=110.0kW，口径=150.0mm，材质偏好=316L，补充说明=\n\n当前可用呆滞库候选设备（已按算法初筛匹配度排序）：\n- ZA150-315 石油化工流程泵（型号 ZA150-315-316L，匹配度 99.5%）：流量260.0 m3/h、扬程125.0 m、功率110.0 kW、口径150.0 mm、材质316L不锈钢；原价¥185000.00，降库价¥132000.00（立省¥53000.00），现货5台\n- 双端面集装式机械密封组件（型号 MS-150-316L，匹配度 80.0%）：流量260.0 m3/h、扬程125.0 m、功率0.0 kW、口径150.0 mm、材质碳化硅/316L；原价¥28000.00，降库价¥19500.00（立省¥8500.00），现货14台\n- 石化高压加氢进料成套系统（型号 CQ-HYD-180，匹配度 43.3%）：流量180.0 m3/h、扬程680.0 m、功率450.0 kW、口径125.0 mm、材质316L+硬质合金；原价¥960000.00，降库价¥7400...','### 一、最优呆滞降库替代方案推荐\n综合流量（260.0 m³/h）、扬程（125.0 m）、功率（110.0 kW）、口径（150.0 mm）及材质（316L）匹配计算，优先推荐 **ZA150-315 石油化工流程泵（ZA150-315-316L）**，综合工况匹配度 **99.5%**。\n\n### 二、候选对比与降本收益\n1. **ZA150-315 石油化工流程泵（ZA150-315-316L）** — 匹配度 **99.5%** | 参数：DN150.0 / 260.0m³/h / 125.0m / 110.0kW / 316L不锈钢 | 原价 ¥185000.00 → 降库特价 **¥132000.00**（单台直省 **¥53000.00**，现货 5 台）\n2. **双端面集装式机械密封组件（MS-150-316L）** — 匹配度 **80.0%** | 参数：DN150.0 / 260.0m³/h / 125.0m / 0.0kW / 碳化硅/316L | 原价 ¥28000.00 → 降库特价 **¥19500.00**（单台直省 **¥8500.00**，现货 14 台）\n3. **石化高压加氢进料成套系统（CQ-HYD-180）** — 匹配度 **43.3%** | 参数：DN125.0 / 180.0m³/h / 680.0m / 450.0kW / 316L+硬质合金 | 原价 ¥960000.00 → 降库特价 **¥740000.00**（单台直省 **¥220000.00**，现货 2 台）\n4. **DY200-150×6 高压除鳞多级泵（DY200-150X6）** — 匹配度 **36.1%** | 参数：DN200.0 / 200.0m³/h / 900.0m / 1250.0kW / 双相不锈钢2205 | 原价 ¥495000.00 → 降库特价 **¥368000.00**（单台直省 **¥127000.00**，现货 2 台）\n\n### 三、拜访客户推荐话术\n> “贵司该项目工况与我司现有一台原厂出厂检验合格的 **ZA150-315-316L** 高度吻合。若选用该现货降库机型，不仅交货期可从常规 45 天缩短至 **7 天内发货**，单台采购成本还可直接优惠 **¥53000.00**，且享受重泵原厂同等三包质保。”\n','CLEARANCE_MATCH',1,'admin'),(2,'2026-12-08 19:56:07.555672',8,'FALLBACK','CQPump-Local-Domain-Engine-v1','商机编号：OPP-20261101\n商机名称：珞璜电厂#2机组给水泵成套改造项目\n客户：华能重庆珞璜发电有限责任公司（正式客户/信用AAA）\n预计金额：¥1850000.00\n预计成交日：2027-01-02\n状态：TRACKING\n负责片区：西南片区（共享片区：华东片区）\n跟踪人员：刘思涵,周凯文\n需求描述：需要1套300MW给水泵成套机组，要求带在线振动温度监控\n客户历史合同数：1\n最新跟踪记录（2条）：\n  - [商务交流] 成套处协同核算整体成本，确认可附赠1套在线状态采集传感器模块提升竞争优势。（下一步：约见周永康部长敲定付款节点）\n  - [技术澄清] 完成300MW给水泵成套机组技术协议初稿对接，确认入口压力1.5MPa与PLC通讯协议。（下一步：本周五提交正式报价并准备投标文件）\n','### 一、商机赢率量化诊断：**96%**（高赢率重点冲刺项目）\n- **客户基础**：华能重庆珞璜发电有限责任公司（正式建档客户，信用等级 AAA）\n- **历史合作与活跃度**：历史已签合同 **1** 份，累计有效跟踪 **2** 次，预计金额 **¥1850000.00**。\n\n### 二、关键风险点预警\n3. 属于跨片区协同项目（共享片区：华东片区），需明确主责片区报价口径避免内部撞单。\n\n### 三、报价、降库与下一步跟进策略\n1. **报价组合**：参考 4.4 价格本对应部门底价，优先通过 4.2.5 检索可替代呆滞现货以提升价格竞争力与交付速度。\n2. **7天行动计划**：3日内约见客户决策层确认技术参数冻结清单；5日内提交正式报价单并启动 4.2.6 投标审批流。\n','OPP_DIAGNOSIS',1,'admin'),(3,'2026-12-08 19:56:07.579687',10,'FALLBACK','CQPump-Local-Domain-Engine-v1','设备型号：ZA150-315-316L\n故障现象：驱动端轴承过热振动大\n\n相似4S经验案例：\n- 《ZA150石化流程泵轴承过热与高频振动处置方案》（型号ZA150-315-316L）：症状=驱动端轴承温度超过75℃，振动速度大于4.5mm/s，伴随高频异响；根因=热态管路应力引起联轴器热对中偏移，叠加轴承润滑脂老化或机封干磨；方案=1.停机做冷态/热态补偿激光对中（径向≤0.05mm）；2.检查轴承游隙并更换SKF重载轴承总成；3.核验PLAN53B冲洗液压力高于密封腔0.15MPa。；备件=BRG-7318BECBM 轴承总成、MS-150-316L 集装机封\n- 《高压除鳞泵入口汽蚀与出口压力波动处理》（型号DY200-150X6）：症状=出口压力剧烈脉动，泵入口发出噼啪爆裂声，流量不足；根因=入口滤网堵塞或水箱液位偏低导致有效汽蚀余量NPSHa低于必需值；方案=1.清洗入口Y型过滤器；2.提升前置增压泵出口压力至0.6MPa以上；3.检查首级叶轮汽蚀剥落情况必要时更换。；备件=首级抗汽蚀双相钢叶轮、入口滤网\n- 《DG360给水泵平衡盘窜量超标及回水压力升高排查》（型号DG36...','### 一、故障智能诊断结论\n针对设备型号 **ZA150-315-316L** 反馈的「驱动端轴承过热振动大」，结合重泵 4S 经验库与运行监测机理分析如下：\n\n### 二、高匹配 4S 历史经验案例\n1. **《ZA150石化流程泵轴承过热与高频振动处置方案》**（适用：ZA150-315-316L）\n   - 典型根因：热态管路应力引起联轴器热对中偏移，叠加轴承润滑脂老化或机封干磨\n   - 处置方案：1.停机做冷态/热态补偿激光对中（径向≤0.05mm）；2.检查轴承游隙并更换SKF重载轴承总成；3.核验PLAN53B冲洗液压力高于密封腔0.15MPa。\n   - 建议备件：BRG-7318BECBM 轴承总成、MS-150-316L 集装机封\n2. **《高压除鳞泵入口汽蚀与出口压力波动处理》**（适用：DY200-150X6）\n   - 典型根因：入口滤网堵塞或水箱液位偏低导致有效汽蚀余量NPSHa低于必需值\n   - 处置方案：1.清洗入口Y型过滤器；2.提升前置增压泵出口压力至0.6MPa以上；3.检查首级叶轮汽蚀剥落情况必要时更换。\n   - 建议备件：首级抗汽蚀双相钢叶轮、入口滤网\n3. **《DG360给水泵平衡盘窜量超标及回水压力升高排查》**（适用：DG360-185X10）\n   - 典型根因：锅炉水含微量杂质导致平衡盘与平衡环端面拉伤磨损，泄漏量激增\n   - 处置方案：1.停机测量转子总窜量；2.拆检更换2Cr13氮化平衡盘套装；3.清洗前置过滤器并将平衡间隙调整至0.15-0.20mm。\n   - 建议备件：BP-DG360-2CR13 平衡盘套装\n\n### 三、质保外呆滞库替代备件建议（降库增效）\n- **DG360高精度平衡盘与平衡环套装（BP-DG360-2CR13）**：呆滞特价 ¥29800.00（原价 ¥42000.00），现货 9 件，质保期外优先推荐可大幅压缩停机等待时间。\n- **双端面集装式机械密封组件（MS-150-316L）**：呆滞特价 ¥19500.00（原价 ¥28000.00），现货 14 件，质保期外优先推荐可大幅压缩停机等待时间。\n\n### 四、近期远程 IoT 异常报警关联\n- 设备 `CQ-PUMP-2026-002`：驱动端轴承温度超过上限(78.4℃ > 75.0)\n- 设备 `CQ-PUMP-2026-002`：轴承座水平振动超过上限(5.2mm/s > 4.5)\n','FAULT_DIAGNOSIS',1,'admin'),(4,'2026-12-08 19:56:07.616237',20,'FALLBACK','CQPump-Local-Domain-Engine-v1','总结逾期回款与呆滞降库情况','### 重泵营销及服务一体化 AI 经营分析简报\n> 针对您的问题：「总结逾期回款与呆滞降库情况」，已实时穿透数据库提取全厂核心指标：\n\n- **营销与合同**：正式客户 **4** 家，在跟活跃商机 **4** 个，累计签订合同 **3** 份，合同总额 **¥2815000.00**。\n- **应收回款风险**：累计实收 **¥996000.00**；当前逾期未回款节点 **2** 笔，逾期金额 **¥628000.00**。\n- **呆滞降库潜力**：当前可盘活呆滞产品/备件 **5** 种，账面原值 **¥4605000.00**。\n- **售后与远程IoT**：进行中售后工单 **2** 单，近期设备越限报警 **6** 条。\n\n### 管理层重点行动建议\n1. **专项催收**：优先跟进逾期合同 `HT-2026-001`（华能重庆珞璜发电有限责任公司，尚欠 ¥244000.00），由片区负责人联合销售内勤发函催收并在 4.5.2 录入到账自动冲抵。\n2. **强化降库**：在 4.2 商机报价与 4.6 质保外维修环节强制推送呆滞库高匹配设备，目标本季度消化 30% 以上呆滞库存。\n3. **主动 4S 维保**：针对远程 IoT 已报警设备 `CQ-PUMP-2026-002`，主动创建售后预警工单变被动抢修为主动服务。\n','EXEC_COPILOT',1,'admin');
/*!40000 ALTER TABLE `pms_ai_chat_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_ai_config`
--

LOCK TABLES `pms_ai_config` WRITE;
/*!40000 ALTER TABLE `pms_ai_config` DISABLE KEYS */;
INSERT INTO `pms_ai_config` VALUES (1,'https://api.deepseek.com/v1','',_binary '','deepseek-chat','OpenAI兼容接口（DeepSeek / 通义千问 / 智谱）',0.3,'2026-12-08 19:56:06.222339');
/*!40000 ALTER TABLE `pms_ai_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_bid_record`
--

LOCK TABLES `pms_bid_record` WRITE;
/*!40000 ALTER TABLE `pms_bid_record` DISABLE KEYS */;
INSERT INTO `pms_bid_record` VALUES (1,'技术方案完备，价格符合成套处底线要求，同意盖章投标','APPROVED','殷佳斌',_binary '\0','BID-20261128-01','2026-12-13','重泵-珞璜电厂300MW给水泵成套投标文件_v2.pdf',1776000.00,'PENDING','2026-12-08 19:56:05.708466','刘思涵',1,'珞璜电厂#2机组给水泵成套改造项目',NULL,'华能重庆珞璜发电有限责任公司');
/*!40000 ALTER TABLE `pms_bid_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_company_notice`
--

LOCK TABLES `pms_company_notice` WRITE;
/*!40000 ALTER TABLE `pms_company_notice` DISABLE KEYS */;
INSERT INTO `pms_company_notice` VALUES (1,'2026Q4降库激励细则.pdf','POLICY','为加快盘活公司呆滞整泵及备品备件库存，自2026年12月起，凡通过营销一体化系统4.2.5降库模块成功匹配并签订合同的业务人员，享受专项降库奖励。','市场部内勤','2026-12-08 19:56:06.161110','殷佳斌','销售人员推荐呆滞库存产品签约成功，提成系数上浮1.8倍，优先保障发运。','2026年第四季度呆滞库存专项降库激励政策通知',18),(2,'CQ-HYD-180白皮书.pdf','NEW_PRODUCT','本系列产品面向大型炼化企业加氢裂化装置，全系列满足API610第11版规范，可直接对接重泵远程IoT状态监视平台。','技术研发中心','2026-12-08 19:56:06.166643','李建国','集成在线振动温度传感器与智能防汽蚀控制算法，效率提升4.2%。','CQ-HYD-180 新一代撬装式高压加氢进料成套机组产品白皮书',18),(3,'一体化系统操作手册_v1.0.pptx','TRAINING','请各片区营销经理及售后工程师于本周五前完成系统操作演练，熟练运用AI助手进行客户工况选型和商机赢率分析。','市场部内勤','2026-12-08 19:56:06.175014','殷佳斌','涵盖商机跨片区传递、呆滞库AI推荐、回款自动消账与4S工单闭环。','营销及服务一体化系统AI智能选型与合同审批操作培训课件',18);
/*!40000 ALTER TABLE `pms_company_notice` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_contract_approval_node`
--

LOCK TABLES `pms_contract_approval_node` WRITE;
/*!40000 ALTER TABLE `pms_contract_approval_node` DISABLE KEYS */;
INSERT INTO `pms_contract_approval_node` VALUES (1,'张明远','REGION_MANAGER','客户资信AAA，价格合规',1,'2026-12-06 19:56:05.721494','片区经理初审','APPROVED',1),(2,'李建国','ADMIN','交期满足总装排产计划',1,'2026-12-06 19:56:05.728563','技术与价格评审','APPROVED',2),(3,'殷佳斌','ADMIN','同意签订执行',1,'2026-12-06 19:56:05.735511','市场部总监终审','APPROVED',3),(4,'陈志强','REGION_MANAGER','同意',2,'2026-12-06 19:56:05.747715','片区经理初审','APPROVED',1),(5,'李建国','ADMIN','同意',2,'2026-12-06 19:56:05.752416','技术与价格评审','APPROVED',2),(6,'殷佳斌','ADMIN','同意签订',2,'2026-12-06 19:56:05.758021','市场部总监终审','APPROVED',3),(7,'王海峰','REGION_MANAGER','客户急需备机，建议加急审批',3,'2026-12-06 19:56:05.771598','片区经理初审','APPROVED',1),(8,'殷佳斌','ADMIN',NULL,3,NULL,'技术与价格评审','PENDING',2),(9,'殷佳斌','ADMIN',NULL,3,NULL,'市场部总监终审','PENDING',3);
/*!40000 ALTER TABLE `pms_contract_approval_node` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_customer`
--

LOCK TABLES `pms_customer` WRITE;
/*!40000 ALTER TABLE `pms_customer` DISABLE KEYS */;
INSERT INTO `pms_customer` VALUES (1,'重庆市江津区珞璜镇工业园A区','央企','023-65881000','2026-12-08 19:56:05.478744','长期战略大客户，年采购锅炉给水泵及备件超600万，信用优良','AAA','华能重庆珞璜发电有限责任公司','火电能源','重庆市江津区珞璜镇1号','023-65881001',1,'西南片区'),(2,'浙江省宁波市镇海区蛟川街道','央企','0574-86442000','2026-12-08 19:56:05.483803','核心石化流程泵客户，对API610标准与耐腐蚀材质要求严格','AAA','中石化镇海炼化分公司','石油化工','宁波市镇海区石化大道88号','0574-86442001',2,'华东片区'),(3,'湖北省武汉市青山区厂前街','国企','027-86893000','2026-12-08 19:56:05.491549','高压除鳞泵主力客户，回款周期90天','AA','宝武钢铁集团武汉钢铁有限公司','冶金钢铁','武汉市青山区冶金大道16号','027-86893001',3,'华北片区'),(4,'重庆市涪陵区白涛化工园区','民营','023-72884000','2026-12-08 19:56:05.496738','成长型客户，偏好高性价比现货与呆滞降库替代方案','A','重庆涪陵化工新材料有限公司','精细化工','重庆市涪陵区白涛镇工业大道9号','023-72884001',1,'西南片区');
/*!40000 ALTER TABLE `pms_customer` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_customer_contact`
--

LOCK TABLES `pms_customer_contact` WRITE;
/*!40000 ALTER TABLE `pms_customer_contact` DISABLE KEYS */;
INSERT INTO `pms_customer_contact` VALUES (1,'1975-04-12',1,'zhouyk@huaneng-cq.cn','男','周永康','13983001122','重点关注锅炉给水泵可靠性与交付周期','决策者','设备部部长'),(2,'1988-09-03',1,'chenxy@huaneng-cq.cn','女','陈小燕','13983001123','负责招标文件审核与付款对账','部门主管','采购主管'),(3,'1978-12-05',2,'wujh@sinopec-zh.cn','男','吴建华','13757402211','API610技术规范把关人','决策者','炼油工程处总工'),(4,'1981-06-18',3,'zhenggq@baowu-wh.cn','男','郑国强','13627203344','高压除鳞泵技改项目负责人','决策者','动力厂厂长'),(5,'1984-01-25',4,'hezm@flchem.cn','男','何志明','13594104455','对交期敏感，愿意接受现货降库机型','决策者','生产副总');
/*!40000 ALTER TABLE `pms_customer_contact` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_customer_visit`
--

LOCK TABLES `pms_customer_visit` WRITE;
/*!40000 ALTER TABLE `pms_customer_visit` DISABLE KEYS */;
INSERT INTO `pms_customer_visit` VALUES (1,'西南片区','重庆市江津区珞璜镇工业园A区','华能重庆珞璜发电有限责任公司','2026-12-08 19:56:05.634923',1,'火电能源','考察300MW机组给水泵大修及成套替换方案','张明远','西南片区','客户对重泵高压平衡鼓技术高度认可，拟于下月启动招标','2026-11-26','周永康、陈小燕','13983001122'),(2,'华东片区','浙江省宁波市镇海区蛟川街道','中石化镇海炼化分公司','2026-12-08 19:56:05.642263',2,'石油化工','审核ZA150-315化工流程泵耐腐蚀试验台测试','周凯文','华东片区','现场水力性能与振动指标全部优于API610标准','2026-12-02','吴建华','13757402211'),(3,'西南片区','重庆市涪陵区白涛化工园区','重庆涪陵化工新材料有限公司','2026-12-08 19:56:05.647539',4,'精细化工','洽谈新产线化工流程泵紧急供货及降库选型','刘思涵','西南片区','对库存呆滞机ZA150-315特价与7天快交表现出强烈意向','2026-12-06','何志明','13594104455');
/*!40000 ALTER TABLE `pms_customer_visit` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_employee_whereabouts`
--

LOCK TABLES `pms_employee_whereabouts` WRITE;
/*!40000 ALTER TABLE `pms_employee_whereabouts` DISABLE KEYS */;
INSERT INTO `pms_employee_whereabouts` VALUES (1,'涪陵白涛工业园','CLIENT_VISIT','2026-12-08','重庆市涪陵区白涛化工园区','拜访涪陵化工何志明副总，推进ZA150呆滞降库方案','西南片区','客户意向强烈','2026-12-08 19:56:06.179507',3,'刘思涵'),(2,'宁波镇海','BUSINESS_TRIP','2026-12-08','宁波镇海炼化项目部','协调HT-2026-002成套合同投料进度款回款','华东片区','预计本周内走款','2026-12-08 19:56:06.185193',4,'周凯文'),(3,'镇海炼化现场','SITE_SERVICE','2026-12-08','镇海炼化加氢车间二区','处理AS-20261201-01轴承温升与振动工单','西南片区','激光对中调试中','2026-12-08 19:56:06.193272',5,'赵铁柱'),(4,'重泵公司A栋302','IN_OFFICE','2026-12-08','重泵公司市场部本部','审批西南片区商机与三包售后工单','西南片区','全天在岗','2026-12-08 19:56:06.198056',2,'张明远');
/*!40000 ALTER TABLE `pms_employee_whereabouts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_equipment_archive`
--

LOCK TABLES `pms_equipment_archive` WRITE;
/*!40000 ALTER TABLE `pms_equipment_archive` DISABLE KEYS */;
INSERT INTO `pms_equipment_archive` VALUES (1,'HT-2026-001',1,'华能重庆珞璜发电有限责任公司','高压锅炉给水泵','珞璜#1机主给水泵A','CQ-PUMP-2026-001','KL-150-D','丹东克隆密封厂','运行平稳，累计2100小时例行紧固过一次机封压盖','华能珞璜电厂1号汽机房0米层','DG360-185X10','额定流量360m³/h,扬程1850m,转速2980rpm','2Cr13平衡盘,集装式机封,SKF轴承','2026-08-10','RUNNING','2028-02-01'),(2,'HT-2026-002',2,'中石化镇海炼化分公司','石化流程泵','镇海炼化加氢进料泵B','CQ-PUMP-2026-002','BG-M7N','博格曼密封','曾出现过轻微机封渗漏，已通过调节冲洗液压力排除','镇海炼化加氢车间二区','ZA150-315-316L','额定流量260m³/h,扬程125m,介质温度145℃','316L叶轮,双端面机封','2026-03-23','ALARM','2027-03-18');
/*!40000 ALTER TABLE `pms_equipment_archive` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_file_attachment`
--

LOCK TABLES `pms_file_attachment` WRITE;
/*!40000 ALTER TABLE `pms_file_attachment` DISABLE KEYS */;
/*!40000 ALTER TABLE `pms_file_attachment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_iot_device_config`
--

LOCK TABLES `pms_iot_device_config` WRITE;
/*!40000 ALTER TABLE `pms_iot_device_config` DISABLE KEYS */;
INSERT INTO `pms_iot_device_config` VALUES (1,400,300,'火电给水泵监测模型','华能重庆珞璜发电有限责任公司','珞璜#1机主给水泵A','CQ-PUMP-2026-001',NULL,358.6,'MTR-LH-FLOW-01','FLOW','m³/h','PT_LH_001','REAL','出口主流量',1,'华能珞璜电厂/1号汽机房/主给水泵A','NORMAL','2026-12-08 19:56:05.938448'),(2,20.5,16,'火电给水泵监测模型','华能重庆珞璜发电有限责任公司','珞璜#1机主给水泵A','CQ-PUMP-2026-001',NULL,18.9,'MTR-LH-PRES-02','PRESSURE','MPa','PT_LH_002','REAL','出口母管压力',1,'华能珞璜电厂/1号汽机房/主给水泵A','NORMAL','2026-12-08 19:56:05.946340'),(3,75,20,'石化高温泵预警模型','中石化镇海炼化分公司','镇海炼化加氢进料泵B','CQ-PUMP-2026-002',NULL,78.4,'MTR-ZH-TEMP-01','TEMPERATURE','℃','PT_ZH_001','REAL','驱动端轴承温度',1,'镇海炼化/加氢车间二区/进料泵B','ALARM','2026-12-08 19:56:05.954091'),(4,4.5,0,'石化高温泵预警模型','中石化镇海炼化分公司','镇海炼化加氢进料泵B','CQ-PUMP-2026-002',NULL,5.2,'MTR-ZH-VIB-02','VIBRATION','mm/s','PT_ZH_002','REAL','轴承座水平振动',1,'镇海炼化/加氢车间二区/进料泵B','ALARM','2026-12-08 19:56:05.961474'),(5,95,72,'火电给水泵监测模型','华能重庆珞璜发电有限责任公司','珞璜#1机主给水泵A','CQ-PUMP-2026-001','(PT_LH_001 * PT_LH_002) / 36.7 * 0.85',84.2,'MTR-LH-EFF-V1','CURRENT','%','PT_LH_EFF','VIRTUAL','机组综合运行效率(虚点)',1,'华能珞璜电厂/1号汽机房/主给水泵A','NORMAL','2026-12-08 19:56:05.969156');
/*!40000 ALTER TABLE `pms_iot_device_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_iot_telemetry`
--

LOCK TABLES `pms_iot_telemetry` WRITE;
/*!40000 ALTER TABLE `pms_iot_telemetry` DISABLE KEYS */;
INSERT INTO `pms_iot_telemetry` VALUES (1,NULL,1,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-FLOW-01','FLOW',352.1,'2026-12-08 11:56:05.976910','m³/h'),(2,NULL,2,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-PRES-02','PRESSURE',18.6,'2026-12-08 11:56:05.976910','MPa'),(3,NULL,3,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-TEMP-01','TEMPERATURE',66.2,'2026-12-08 11:56:05.976910','℃'),(4,NULL,4,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-VIB-02','VIBRATION',3.1,'2026-12-08 11:56:05.976910','mm/s'),(5,NULL,1,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-FLOW-01','FLOW',355.4,'2026-12-08 12:56:06.006399','m³/h'),(6,NULL,2,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-PRES-02','PRESSURE',18.7,'2026-12-08 12:56:06.006399','MPa'),(7,NULL,3,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-TEMP-01','TEMPERATURE',68.5,'2026-12-08 12:56:06.006399','℃'),(8,NULL,4,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-VIB-02','VIBRATION',3.3,'2026-12-08 12:56:06.006399','mm/s'),(9,NULL,1,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-FLOW-01','FLOW',360.2,'2026-12-08 13:56:06.029763','m³/h'),(10,NULL,2,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-PRES-02','PRESSURE',19,'2026-12-08 13:56:06.029763','MPa'),(11,NULL,3,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-TEMP-01','TEMPERATURE',70.1,'2026-12-08 13:56:06.029763','℃'),(12,NULL,4,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-VIB-02','VIBRATION',3.6,'2026-12-08 13:56:06.029763','mm/s'),(13,NULL,1,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-FLOW-01','FLOW',358.8,'2026-12-08 14:56:06.049739','m³/h'),(14,NULL,2,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-PRES-02','PRESSURE',18.8,'2026-12-08 14:56:06.049739','MPa'),(15,NULL,3,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-TEMP-01','TEMPERATURE',72.4,'2026-12-08 14:56:06.049739','℃'),(16,NULL,4,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-VIB-02','VIBRATION',3.9,'2026-12-08 14:56:06.049739','mm/s'),(17,NULL,1,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-FLOW-01','FLOW',361.5,'2026-12-08 15:56:06.069345','m³/h'),(18,NULL,2,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-PRES-02','PRESSURE',19.1,'2026-12-08 15:56:06.069345','MPa'),(19,NULL,3,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-TEMP-01','TEMPERATURE',74,'2026-12-08 15:56:06.069345','℃'),(20,NULL,4,'CQ-PUMP-2026-002',_binary '\0','MTR-ZH-VIB-02','VIBRATION',4.2,'2026-12-08 15:56:06.069345','mm/s'),(21,NULL,1,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-FLOW-01','FLOW',356.9,'2026-12-08 16:56:06.096727','m³/h'),(22,NULL,2,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-PRES-02','PRESSURE',18.8,'2026-12-08 16:56:06.096727','MPa'),(23,'驱动端轴承温度超过上限(75.8℃ > 75.0)',3,'CQ-PUMP-2026-002',_binary '','MTR-ZH-TEMP-01','TEMPERATURE',75.8,'2026-12-08 16:56:06.096727','℃'),(24,'轴承座水平振动超过上限(4.6mm/s > 4.5)',4,'CQ-PUMP-2026-002',_binary '','MTR-ZH-VIB-02','VIBRATION',4.6,'2026-12-08 16:56:06.096727','mm/s'),(25,NULL,1,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-FLOW-01','FLOW',359,'2026-12-08 17:56:06.118781','m³/h'),(26,NULL,2,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-PRES-02','PRESSURE',18.9,'2026-12-08 17:56:06.118781','MPa'),(27,'驱动端轴承温度超过上限(77.2℃ > 75.0)',3,'CQ-PUMP-2026-002',_binary '','MTR-ZH-TEMP-01','TEMPERATURE',77.2,'2026-12-08 17:56:06.118781','℃'),(28,'轴承座水平振动超过上限(4.9mm/s > 4.5)',4,'CQ-PUMP-2026-002',_binary '','MTR-ZH-VIB-02','VIBRATION',4.9,'2026-12-08 17:56:06.118781','mm/s'),(29,NULL,1,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-FLOW-01','FLOW',358.6,'2026-12-08 18:56:06.141247','m³/h'),(30,NULL,2,'CQ-PUMP-2026-001',_binary '\0','MTR-LH-PRES-02','PRESSURE',18.9,'2026-12-08 18:56:06.141247','MPa'),(31,'驱动端轴承温度超过上限(78.4℃ > 75.0)',3,'CQ-PUMP-2026-002',_binary '','MTR-ZH-TEMP-01','TEMPERATURE',78.4,'2026-12-08 18:56:06.141247','℃'),(32,'轴承座水平振动超过上限(5.2mm/s > 4.5)',4,'CQ-PUMP-2026-002',_binary '','MTR-ZH-VIB-02','VIBRATION',5.2,'2026-12-08 18:56:06.141247','mm/s');
/*!40000 ALTER TABLE `pms_iot_telemetry` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_maintenance_plan`
--

LOCK TABLES `pms_maintenance_plan` WRITE;
/*!40000 ALTER TABLE `pms_maintenance_plan` DISABLE KEYS */;
INSERT INTO `pms_maintenance_plan` VALUES (1,90,'每90天检查平衡盘窜量、复核联轴器激光对中、化验润滑油水分并清洗滤网','2026-12-16','MODEL_CATEGORY','平衡盘垫片、润滑油滤芯、O型密封圈','ACTIVE','高压锅炉给水泵','DG系列高压锅炉给水泵标准保养计划'),(2,90,'检查API610双端面机封冲洗液压力、监测轴承温度与壳体振动频谱','2027-01-02','MODEL_CATEGORY','碳化硅动静环、FPM密封圈','ACTIVE','石化流程泵','ZA系列石化流程泵季度维保计划'),(3,30,'针对高温介质工况每月专项排查驱动端轴承温升与机封渗漏','2026-12-06','SPECIFIC_EQUIPMENT','双端面集装机封组件(MS-150-316L)','ACTIVE','CQ-PUMP-2026-002','镇海炼化加氢进料泵B专项巡检');
/*!40000 ALTER TABLE `pms_maintenance_plan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_operation_log`
--

LOCK TABLES `pms_operation_log` WRITE;
/*!40000 ALTER TABLE `pms_operation_log` DISABLE KEYS */;
INSERT INTO `pms_operation_log` VALUES (1,'用户登录','2026-12-08 19:56:07.283808','127.0.0.1','系统认证','[{username=admin, password=123456}]','system'),(2,'调用AI呆滞库选型推荐','2026-12-08 19:56:07.534271','127.0.0.1','AI智能选型降库','[{flowRate=260, head=125, motorPower=110, caliber=150, material=316L}]','admin'),(3,'调用AI商机赢率分析','2026-12-08 19:56:07.561142','127.0.0.1','AI商机诊断','[{opportunityId=1}]','admin'),(4,'调用AI故障根因与4S经验匹配','2026-12-08 19:56:07.584943','127.0.0.1','AI售后故障诊断','[{equipmentModel=ZA150-315-316L, symptom=驱动端轴承过热振动大}]','admin'),(5,'自然语言经营分析问答','2026-12-08 19:56:07.621734','127.0.0.1','AI经营助手','[{question=总结逾期回款与呆滞降库情况}]','admin');
/*!40000 ALTER TABLE `pms_operation_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_opportunity_track`
--

LOCK TABLES `pms_opportunity_track` WRITE;
/*!40000 ALTER TABLE `pms_opportunity_track` DISABLE KEYS */;
INSERT INTO `pms_opportunity_track` VALUES (1,'完成300MW给水泵成套机组技术协议初稿对接，确认入口压力1.5MPa与PLC通讯协议。','本周五提交正式报价并准备投标文件',1,'技术澄清','2026-12-08 19:56:05.681012','刘思涵'),(2,'成套处协同核算整体成本，确认可附赠1套在线状态采集传感器模块提升竞争优势。','约见周永康部长敲定付款节点',1,'商务交流','2026-12-08 19:56:05.687441','周凯文'),(3,'通过4.2.5呆滞库匹配推荐2台ZA150-315-316L现货，客户认可降库价¥13.2万/台。','本周确认锁定降库并起草合同',2,'降库推荐','2026-12-08 19:56:05.694112','刘思涵');
/*!40000 ALTER TABLE `pms_opportunity_track` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_price_book`
--

LOCK TABLES `pms_price_book` WRITE;
/*!40000 ALTER TABLE `pms_price_book` DISABLE KEYS */;
INSERT INTO `pms_price_book` VALUES (1,'销售处','2026-11-08',635000.00,'SINGLE_PUMP',1,'DG360-185X10','DG360-185×10 高压锅炉给水泵','火电直供指导价',680000.00,'2026-12-08 19:56:05.592495','殷佳斌'),(2,'成套处','2026-11-08',615000.00,'SINGLE_PUMP',1,'DG360-185X10','DG360-185×10 高压锅炉给水泵','成套集成内部结算价',655000.00,'2026-12-08 19:56:05.600863','殷佳斌'),(3,'外贸处','2026-11-08',700000.00,'SINGLE_PUMP',1,'DG360-185X10','DG360-185×10 高压锅炉给水泵','出口含海运包装与英文认证价',748000.00,'2026-12-08 19:56:05.609083','殷佳斌'),(4,'销售处','2026-11-08',162000.00,'SINGLE_PUMP',2,'ZA150-315-316L','ZA150-315 石油化工流程泵','国内石化标准价',185000.00,'2026-12-08 19:56:05.614458','殷佳斌'),(5,'外贸处','2026-11-08',188000.00,'SINGLE_PUMP',2,'ZA150-315-316L','ZA150-315 石油化工流程泵','API610出口价',210000.00,'2026-12-08 19:56:05.618998','殷佳斌'),(6,'成套处','2026-11-08',1720000.00,'COMPLETE_SET',4,'CQ-SET-300MW','300MW火电给水泵成套机组','成套主推价',1850000.00,'2026-12-08 19:56:05.624409','殷佳斌'),(7,'销售处','2026-11-08',24000.00,'SPARE_PART',6,'MS-150-316L','双端面集装式机械密封组件','售后备件标准价',28000.00,'2026-12-08 19:56:05.629424','殷佳斌');
/*!40000 ALTER TABLE `pms_price_book` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_product`
--

LOCK TABLES `pms_product` WRITE;
/*!40000 ALTER TABLE `pms_product` DISABLE KEYS */;
INSERT INTO `pms_product` VALUES (1,680000.00,200,'SINGLE_PUMP','AVAILABLE',NULL,NULL,'2026-12-08 19:56:05.540237',45,360,1850,1.2,_binary '\0','2Cr13不锈钢','DG360-185X10',2800,'DG360-185×10 高压锅炉给水泵',19.5,'DG系列锅炉给水泵技术样本.pdf','多级节段式离心泵，适用于300MW火电机组',NULL,3,4200),(2,185000.00,150,'SINGLE_PUMP','AVAILABLE',NULL,NULL,'2026-12-08 19:56:05.547268',30,260,125,0.6,_binary '','316L不锈钢','ZA150-315-316L',110,'ZA150-315 石油化工流程泵',2.5,'ZA化工流程泵样本.pdf','符合API610标准，单级悬臂式化工流程泵',132000.00,5,860),(3,495000.00,200,'SINGLE_PUMP','AVAILABLE',NULL,NULL,'2026-12-08 19:56:05.552954',40,200,900,0.8,_binary '','双相不锈钢2205','DY200-150X6',1250,'DY200-150×6 高压除鳞多级泵',12,'DY高压除鳞泵手册.pdf','热轧产线高压除鳞专用卧式多级泵',368000.00,2,3100),(4,1850000.00,250,'COMPLETE_SET','AVAILABLE',NULL,NULL,'2026-12-08 19:56:05.560799',75,420,1920,1.5,_binary '\0','ZG1Cr13+钛合金密封','CQ-SET-300MW',3200,'300MW火电给水泵成套机组',21,'成套给水泵机组技术协议.pdf','含主泵、前置泵、液力偶合器、润滑油站及PLC控制柜',NULL,1,11500),(5,960000.00,125,'COMPLETE_SET','AVAILABLE',NULL,NULL,'2026-12-08 19:56:05.566219',60,180,680,1,_binary '','316L+硬质合金','CQ-HYD-180',450,'石化高压加氢进料成套系统',8.5,'撬装成套技术手册.pdf','撬装式成套系统，带在线状态监测仪表',740000.00,2,5400),(6,28000.00,150,'SPARE_PART','AVAILABLE',NULL,NULL,'2026-12-08 19:56:05.571802',7,260,125,0.6,_binary '','碳化硅/316L','MS-150-316L',0,'双端面集装式机械密封组件',3,'机封安装图.pdf','适配ZA150系列石化流程泵，耐高温腐蚀',19500.00,14,24),(7,42000.00,200,'SPARE_PART','AVAILABLE',NULL,NULL,'2026-12-08 19:56:05.577715',10,360,1850,1.2,_binary '','2Cr13氮化处理','BP-DG360-2CR13',0,'DG360高精度平衡盘与平衡环套装',19.5,'平衡盘装配说明.pdf','DG360给水泵核心易损备件，原厂精密动平衡',29800.00,9,68),(8,18500.00,180,'SPARE_PART','AVAILABLE',NULL,NULL,'2026-12-08 19:56:05.584562',5,200,900,0.5,_binary '\0','高碳铬轴承钢','BRG-7318BECBM',0,'SKF重载角接触轴承总成',12,'轴承选型卡片.pdf','高压除鳞泵与多级泵驱动端重载轴承组',NULL,18,18);
/*!40000 ALTER TABLE `pms_product` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_receivable_payment`
--

LOCK TABLES `pms_receivable_payment` WRITE;
/*!40000 ALTER TABLE `pms_receivable_payment` DISABLE KEYS */;
INSERT INTO `pms_receivable_payment` VALUES (1,708000.00,'HT-2026-001',1,'2026-12-08 19:56:05.844111','华能重庆珞璜发电有限责任公司','首付款(30%)消账¥408000；进度款(40%)消账¥300000','刘思涵','2026-11-18','银行电汇','PZ-20261118-01');
/*!40000 ALTER TABLE `pms_receivable_payment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_receivable_plan`
--

LOCK TABLES `pms_receivable_plan` WRITE;
/*!40000 ALTER TABLE `pms_receivable_plan` DISABLE KEYS */;
INSERT INTO `pms_receivable_plan` VALUES (1,'HT-2026-001',1,'华能重庆珞璜发电有限责任公司','销售处','2026-10-04',408000.00,408000.00,'西南片区','已按期电汇到账','首付款(30%)','PAID'),(2,'HT-2026-001',1,'华能重庆珞璜发电有限责任公司','销售处','2026-11-28',544000.00,300000.00,'西南片区','尚余24.4万逾期，需催收','进度款(40%)','OVERDUE'),(3,'HT-2026-001',1,'华能重庆珞璜发电有限责任公司','销售处','2026-12-18',272000.00,0.00,'西南片区','15日内即将到期提醒','发货验收款(20%)','UNPAID'),(4,'HT-2026-001',1,'华能重庆珞璜发电有限责任公司','销售处','2027-06-06',136000.00,0.00,'西南片区','质保期满结算','质保金(10%)','UNPAID'),(5,'HT-2026-002',2,'中石化镇海炼化分公司','成套处','2026-11-08',288000.00,288000.00,'华东片区','已到账','预付款(30%)','PAID'),(6,'HT-2026-002',2,'中石化镇海炼化分公司','成套处','2026-12-05',384000.00,0.00,'华东片区','已逾期3天，待客户财务走款','投料进度款(40%)','OVERDUE'),(7,'HT-2026-002',2,'中石化镇海炼化分公司','成套处','2027-01-22',288000.00,0.00,'华东片区','货到验收付款','尾款(30%)','UNPAID');
/*!40000 ALTER TABLE `pms_receivable_plan` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_region_transfer_log`
--

LOCK TABLES `pms_region_transfer_log` WRITE;
/*!40000 ALTER TABLE `pms_region_transfer_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `pms_region_transfer_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_return_pump`
--

LOCK TABLES `pms_return_pump` WRITE;
/*!40000 ALTER TABLE `pms_return_pump` DISABLE KEYS */;
INSERT INTO `pms_return_pump` VALUES (1,'2026-12-11','HT-2026-001',1,'华能重庆珞璜发电有限责任公司','DG360-089拆解检测报告.pdf','2026-12-15','DG360-总装安装图-A2.dwg','运行部2026-12月第2批急修计划','DG360-装箱清单-2026.xlsx','主轴×1、2Cr13叶轮×10、导叶×10、平衡盘套装×1、SKF轴承组×2、机械密封×2','有偿大修首付款已到账','DG360-185X10','RP-2026-089',1,'ASSEMBLING','叶轮口环×10、平衡盘套装×1、机械密封×2','2026-11-20','运行满30000小时叶轮口环磨损导致扬程下降','返厂大修恢复原出厂水力性能与动平衡G2.5等级');
/*!40000 ALTER TABLE `pms_return_pump` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_sales_contract`
--

LOCK TABLES `pms_sales_contract` WRITE;
/*!40000 ALTER TABLE `pms_sales_contract` DISABLE KEYS */;
INSERT INTO `pms_sales_contract` VALUES (1,'APPROVED',70,NULL,'HT-2026-001','华能珞璜电厂#1机组高压给水泵供货合同','2026-12-08 19:56:05.714909','刘思涵',3,1,'华能重庆珞璜发电有限责任公司','2026-12-23','销售处',100,'主轴与叶轮转子动平衡已验收通过，正在总装试车台准备水压试验','ASSEMBLY','[{\"name\":\"DG360-185×10 高压锅炉给水泵\",\"qty\":2,\"price\":680000}]',95,NULL,100,1,'西南片区','2026-09-24','执行GB/T 3215及电力行业标准，质保期18个月，含现场指导安装调试',1360000.00),(2,'APPROVED',15,NULL,'HT-2026-002','中石化镇海炼化API610化工泵成套合同','2026-12-08 19:56:05.741531','周凯文',3,2,'中石化镇海炼化分公司','2027-01-12','成套处',100,'316L泵体铸件已进厂超声波探伤合格，进入数控精加工','MACHINING','[{\"name\":\"石化高压加氢进料成套系统\",\"qty\":1,\"price\":960000}]',60,NULL,85,2,'华东片区','2026-10-29','严格执行API610第11版标准，附带远程振动/温度采集变送器',960000.00),(3,'IN_APPROVAL',0,NULL,'HT-2026-003','宝武武汉钢铁高压除鳞泵技改合同','2026-12-08 19:56:05.763970','张明远',2,3,'宝武钢铁集团武汉钢铁有限公司','2027-01-22','销售处',0,'待审批完成后下发设计任务书','NOT_STARTED','[{\"name\":\"DY200-150×6 高压除鳞多级泵\",\"qty\":1,\"price\":495000}]',0,NULL,0,3,'华北片区','2026-12-03','热轧产线停机窗口48小时内完成现场对中调试',495000.00);
/*!40000 ALTER TABLE `pms_sales_contract` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_sales_opportunity`
--

LOCK TABLES `pms_sales_opportunity` WRITE;
/*!40000 ALTER TABLE `pms_sales_opportunity` DISABLE KEYS */;
INSERT INTO `pms_sales_opportunity` VALUES (1,'刘思涵,周凯文',NULL,'周永康','13983001122','2026-12-08 19:56:05.653300','刘思涵',1,'华能重庆珞璜发电有限责任公司','需要1套300MW给水泵成套机组，要求带在线振动温度监控','成套处',1850000.00,'2027-01-02','OPP-20261101','珞璜电厂#2机组给水泵成套改造项目',1,'西南片区','华东片区','老客户技改','TRACKING',_binary '\0','2026-12-08 19:56:05.653304'),(2,'刘思涵',NULL,'何志明','13594104455','2026-12-08 19:56:05.660112','刘思涵',4,'重庆涪陵化工新材料有限公司','需要2台DN150、流量250-280m3/h、扬程120-130m、316L耐腐蚀流程泵，交期越快越好','销售处',264000.00,'2026-12-20','OPP-20261118','涪陵化工二期流程泵紧急替代采购',1,'西南片区','','客户来访','TRACKING',_binary '\0','2026-12-08 19:56:05.660117'),(3,'张明远',NULL,'马工','13811009988','2026-12-08 19:56:05.667273','张明远',NULL,'华北某煤化工拟建项目(临时)','初期沟通阶段，客户名称待设计院确认后补录正式档案','销售处',920000.00,'2027-02-06','OPP-20261202','华北某大型煤化工高压泵潜在项目',3,'华北片区','西南片区','展会线索','SUBMITTED',_binary '','2026-12-08 19:56:05.667279'),(4,'',NULL,'吴建华','13757402211','2026-12-08 19:56:05.675183','林嘉禾',2,'中石化镇海炼化分公司','草稿状态，可演示编辑/删除/提交锁定流程','外贸处',420000.00,'2027-01-17','OPP-20261206','东南亚电厂出口备品备件框架采购',4,'海外业务片区','','外贸转介','DRAFT',_binary '\0','2026-12-08 19:56:05.675190');
/*!40000 ALTER TABLE `pms_sales_opportunity` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_sales_quote`
--

LOCK TABLES `pms_sales_quote` WRITE;
/*!40000 ALTER TABLE `pms_sales_quote` DISABLE KEYS */;
INSERT INTO `pms_sales_quote` VALUES (1,'2026-12-08 19:56:05.699661','周凯文','华能重庆珞璜发电有限责任公司','成套处',0.96,1776000.00,'[{\"productId\":4,\"name\":\"300MW火电给水泵成套机组\",\"model\":\"CQ-SET-300MW\",\"qty\":1,\"unitPrice\":1850000}]',1,'珞璜电厂#2机组给水泵成套改造项目','QT-20261125-01','ACTIVE',1850000.00,'2027-01-07');
/*!40000 ALTER TABLE `pms_sales_quote` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_sales_region`
--

LOCK TABLES `pms_sales_region` WRITE;
/*!40000 ALTER TABLE `pms_sales_region` DISABLE KEYS */;
INSERT INTO `pms_sales_region` VALUES (1,'2026-12-08 19:56:05.385561','覆盖重庆、四川、云南、贵州火电与石化客户','张明远','销售处','PQ-SW','西南片区'),(2,'2026-12-08 19:56:05.421164','覆盖上海、江苏、浙江大型炼化及成套项目','陈志强','成套处','PQ-EC','华东片区'),(3,'2026-12-08 19:56:05.428537','覆盖北京、河北、山东、山西核电与冶金客户','王海峰','销售处','PQ-NC','华北片区'),(4,'2026-12-08 19:56:05.433869','覆盖东南亚、中东出口工业泵项目','林嘉禾','外贸处','PQ-OS','海外业务片区');
/*!40000 ALTER TABLE `pms_sales_region` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_service_experience`
--

LOCK TABLES `pms_service_experience` WRITE;
/*!40000 ALTER TABLE `pms_service_experience` DISABLE KEYS */;
INSERT INTO `pms_service_experience` VALUES (1,'赵铁柱','2026-12-08 19:56:05.915775','高压锅炉给水泵','DG360-185X10','平衡管压力持续升高超过0.8MPa，泵体尾部轻微异响，轴向窜动增大','BP-DG360-2CR13 平衡盘套装','锅炉水含微量杂质导致平衡盘与平衡环端面拉伤磨损，泄漏量激增','1.停机测量转子总窜量；2.拆检更换2Cr13氮化平衡盘套装；3.清洗前置过滤器并将平衡间隙调整至0.15-0.20mm。','DG360给水泵平衡盘窜量超标及回水压力升高排查'),(2,'赵铁柱','2026-12-08 19:56:05.923798','石化流程泵','ZA150-315-316L','驱动端轴承温度超过75℃，振动速度大于4.5mm/s，伴随高频异响','BRG-7318BECBM 轴承总成、MS-150-316L 集装机封','热态管路应力引起联轴器热对中偏移，叠加轴承润滑脂老化或机封干磨','1.停机做冷态/热态补偿激光对中（径向≤0.05mm）；2.检查轴承游隙并更换SKF重载轴承总成；3.核验PLAN53B冲洗液压力高于密封腔0.15MPa。','ZA150石化流程泵轴承过热与高频振动处置方案'),(3,'赵铁柱','2026-12-08 19:56:05.928872','高压除鳞泵','DY200-150X6','出口压力剧烈脉动，泵入口发出噼啪爆裂声，流量不足','首级抗汽蚀双相钢叶轮、入口滤网','入口滤网堵塞或水箱液位偏低导致有效汽蚀余量NPSHa低于必需值','1.清洗入口Y型过滤器；2.提升前置增压泵出口压力至0.6MPa以上；3.检查首级叶轮汽蚀剥落情况必要时更换。','高压除鳞泵入口汽蚀与出口压力波动处理');
/*!40000 ALTER TABLE `pms_service_experience` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_service_ticket`
--

LOCK TABLES `pms_service_ticket` WRITE;
/*!40000 ALTER TABLE `pms_service_ticket` DISABLE KEYS */;
INSERT INTO `pms_service_ticket` VALUES (1,'赵铁柱',NULL,NULL,'HT-2026-002',2,'2026-12-08 19:56:05.865297','刘思涵',2,'中石化镇海炼化分公司','ZA150-315-316L','CQ-PUMP-2026-002',NULL,NULL,'加氢进料泵B运行中驱动端轴承温度升至78℃，伴随轻微高频振动（5.2mm/s）','按合同质保条款执行',NULL,'轴承对中复核及机封冲洗排查方案.docx','镇海炼化现场振动频谱截图.pdf','FAULT_HANDLING','IN_PROGRESS','AS-20261201-01',NULL,'NOT_REQUIRED'),(2,NULL,NULL,NULL,'HT-2026-001',1,'2026-12-08 19:56:05.878506','张明远',1,'华能重庆珞璜发电有限责任公司','DG360-185X10','CQ-PUMP-2026-001',NULL,NULL,'平衡盘回水管路压力偏高，申请原厂技术员免费检查间隙','申请无偿三包（待领导审核）',NULL,NULL,'珞璜电厂三包服务联系函.pdf','FREE_WARRANTY','PENDING_APPROVAL','AS-20261205-02',NULL,'PENDING');
/*!40000 ALTER TABLE `pms_service_ticket` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_service_track_log`
--

LOCK TABLES `pms_service_track_log` WRITE;
/*!40000 ALTER TABLE `pms_service_track_log` DISABLE KEYS */;
INSERT INTO `pms_service_track_log` VALUES (1,'2026-12-08 19:56:05.871338','赵铁柱','已抵达镇海炼化现场，红外测温确认驱动端轴承76℃，联轴器径向跳动偏大0.12mm，正在激光重新对中。','拟更换联轴器弹性垫与润滑油',1);
/*!40000 ALTER TABLE `pms_service_track_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_sys_user`
--

LOCK TABLES `pms_sys_user` WRITE;
/*!40000 ALTER TABLE `pms_sys_user` DISABLE KEYS */;
INSERT INTO `pms_sys_user` VALUES (1,'1998-05-16','2026-12-08 19:56:05.441935','市场部','男','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','13800138001','市场部总监/系统管理员','殷佳斌',1,'西南片区','ADMIN','ACTIVE','admin'),(2,'1986-08-22','2026-12-08 19:56:05.448302','销售处','男','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','13800138002','西南片区负责人','张明远',1,'西南片区','REGION_MANAGER','ACTIVE','manager'),(3,'1995-03-11','2026-12-08 19:56:05.453901','销售处','女','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','13800138003','高级营销经理','刘思涵',1,'西南片区','SALES','ACTIVE','sales'),(4,'1993-11-04','2026-12-08 19:56:05.458998','成套处','男','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','13800138004','成套项目经理','周凯文',2,'华东片区','SALES','ACTIVE','sales2'),(5,'1989-07-19','2026-12-08 19:56:05.464058','售后服务部','男','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','13800138005','高级售后工程师','赵铁柱',1,'西南片区','SERVICE_ENGINEER','ACTIVE','service'),(6,'1990-02-14','2026-12-08 19:56:05.471172','外贸处','女','8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92','13800138006','外贸片区经理','林嘉禾',4,'海外业务片区','REGION_MANAGER','ACTIVE','foreign');
/*!40000 ALTER TABLE `pms_sys_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping data for table `pms_weekly_report`
--

LOCK TABLES `pms_weekly_report` WRITE;
/*!40000 ALTER TABLE `pms_weekly_report` DISABLE KEYS */;
INSERT INTO `pms_weekly_report` VALUES (1,'2026-12-08 19:56:06.205839','涪陵化工希望将质保期延长至18个月，需成套/售后部确认。','降库推进扎实，下周重点紧盯珞璜开标与逾期回款。','1.参加珞璜电厂开标并跟进评标结果；\n2.锁定涪陵化工降库产品并起草正式销售合同；\n3.跟进HT-2026-001剩余24.4万逾期款项。','西南片区','2026-12-07 19:56:06.205874','张明远','REVIEWED','1.完成华能珞璜电厂300MW成套项目投标文件盖章审批；\n2.拜访涪陵化工，通过AI智能选型成功匹配2台ZA150呆滞库存；\n3.催收HT-2026-001进度款到账30万元。',3,'刘思涵','2026年第49周（12.01-12.07）'),(2,'2026-12-08 19:56:06.211919','建议在镇海现场常备1套MS-150-316L呆滞库机封备件。',NULL,'1.完成镇海炼化激光对中与试运行验收并提交片区领导回访；\n2.前往珞璜电厂核查平衡盘回水压力。','西南片区',NULL,NULL,'SUBMITTED','1.响应镇海炼化加氢泵B高温振动报警，完成现场频谱诊断；\n2.沉淀3条4S典型故障经验入库；\n3.跟进返厂大修泵RP-2026-089装配进度。',5,'赵铁柱','2026年第49周（12.01-12.07）');
/*!40000 ALTER TABLE `pms_weekly_report` ENABLE KEYS */;
UNLOCK TABLES;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-08 19:56:18
