package edu.cju.pms.config;

import edu.cju.pms.entity.base.*;
import edu.cju.pms.entity.contract.ContractApprovalNode;
import edu.cju.pms.entity.contract.SalesContract;
import edu.cju.pms.entity.office.CompanyNotice;
import edu.cju.pms.entity.office.EmployeeWhereabouts;
import edu.cju.pms.entity.office.WeeklyReport;
import edu.cju.pms.entity.price.PriceBookItem;
import edu.cju.pms.entity.receivable.ReceivablePayment;
import edu.cju.pms.entity.receivable.ReceivablePlan;
import edu.cju.pms.entity.sales.*;
import edu.cju.pms.entity.service.*;
import edu.cju.pms.entity.sys.AiConfig;
import edu.cju.pms.entity.sys.SysUser;
import edu.cju.pms.repository.*;
import edu.cju.pms.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final SalesRegionRepository regionRepo;
    private final SysUserRepository userRepo;
    private final CustomerRepository customerRepo;
    private final CustomerContactRepository contactRepo;
    private final ProductRepository productRepo;
    private final CustomerVisitRepository visitRepo;
    private final SalesOpportunityRepository oppRepo;
    private final OpportunityTrackRepository trackRepo;
    private final SalesQuoteRepository quoteRepo;
    private final BidRecordRepository bidRepo;
    private final SalesContractRepository contractRepo;
    private final ContractApprovalNodeRepository approvalRepo;
    private final PriceBookRepository priceBookRepo;
    private final ReceivablePlanRepository planRepo;
    private final ReceivablePaymentRepository paymentRepo;
    private final ServiceTicketRepository ticketRepo;
    private final ServiceTrackLogRepository serviceTrackRepo;
    private final ReturnPumpRecordRepository returnPumpRepo;
    private final EquipmentArchiveRepository equipmentRepo;
    private final MaintenancePlanRepository maintenanceRepo;
    private final ServiceExperienceRepository expRepo;
    private final IotDeviceConfigRepository iotConfigRepo;
    private final IotTelemetryRepository telemetryRepo;
    private final CompanyNoticeRepository noticeRepo;
    private final EmployeeWhereaboutsRepository whereaboutsRepo;
    private final WeeklyReportRepository reportRepo;
    private final AiConfigRepository aiConfigRepo;

    public DataInitializer(SalesRegionRepository regionRepo, SysUserRepository userRepo,
                           CustomerRepository customerRepo, CustomerContactRepository contactRepo,
                           ProductRepository productRepo, CustomerVisitRepository visitRepo,
                           SalesOpportunityRepository oppRepo, OpportunityTrackRepository trackRepo,
                           SalesQuoteRepository quoteRepo, BidRecordRepository bidRepo,
                           SalesContractRepository contractRepo, ContractApprovalNodeRepository approvalRepo,
                           PriceBookRepository priceBookRepo, ReceivablePlanRepository planRepo,
                           ReceivablePaymentRepository paymentRepo, ServiceTicketRepository ticketRepo,
                           ServiceTrackLogRepository serviceTrackRepo, ReturnPumpRecordRepository returnPumpRepo,
                           EquipmentArchiveRepository equipmentRepo, MaintenancePlanRepository maintenanceRepo,
                           ServiceExperienceRepository expRepo, IotDeviceConfigRepository iotConfigRepo,
                           IotTelemetryRepository telemetryRepo, CompanyNoticeRepository noticeRepo,
                           EmployeeWhereaboutsRepository whereaboutsRepo, WeeklyReportRepository reportRepo,
                           AiConfigRepository aiConfigRepo) {
        this.regionRepo = regionRepo;
        this.userRepo = userRepo;
        this.customerRepo = customerRepo;
        this.contactRepo = contactRepo;
        this.productRepo = productRepo;
        this.visitRepo = visitRepo;
        this.oppRepo = oppRepo;
        this.trackRepo = trackRepo;
        this.quoteRepo = quoteRepo;
        this.bidRepo = bidRepo;
        this.contractRepo = contractRepo;
        this.approvalRepo = approvalRepo;
        this.priceBookRepo = priceBookRepo;
        this.planRepo = planRepo;
        this.paymentRepo = paymentRepo;
        this.ticketRepo = ticketRepo;
        this.serviceTrackRepo = serviceTrackRepo;
        this.returnPumpRepo = returnPumpRepo;
        this.equipmentRepo = equipmentRepo;
        this.maintenanceRepo = maintenanceRepo;
        this.expRepo = expRepo;
        this.iotConfigRepo = iotConfigRepo;
        this.telemetryRepo = telemetryRepo;
        this.noticeRepo = noticeRepo;
        this.whereaboutsRepo = whereaboutsRepo;
        this.reportRepo = reportRepo;
        this.aiConfigRepo = aiConfigRepo;
    }

    @Override
    public void run(String... args) {
        if (userRepo.count() > 0) {
            ensureTechReviewerAndSyncNodes();
            ensureHistoricalIotAndSeedPayments();
            return;
        }
        log.info("初始化重庆水泵厂营销及服务一体化管理系统演示数据...");

        // 1. 销售片区
        SalesRegion rSw = saveRegion("PQ-SW", "西南片区", "销售处", "张明远", "覆盖重庆、四川、云南、贵州火电与石化客户");
        SalesRegion rEc = saveRegion("PQ-EC", "华东片区", "成套处", "陈志强", "覆盖上海、江苏、浙江大型炼化及成套项目");
        SalesRegion rNc = saveRegion("PQ-NC", "华北片区", "销售处", "王海峰", "覆盖北京、河北、山东、山西核电与冶金客户");
        SalesRegion rOs = saveRegion("PQ-OS", "海外业务片区", "外贸处", "林嘉禾", "覆盖东南亚、中东出口工业泵项目");

        // 2. 系统账号与营销/售后人员
        String pwd = AuthService.sha256("123456");
        SysUser uAdmin = saveUser("admin", pwd, "殷佳斌", "ADMIN", "市场部", rSw, "男", LocalDate.of(1998, 5, 16), "13800138001", "市场部总监/系统管理员");
        saveUser("tech", pwd, "李建国", "TECH_REVIEWER", "技术部", rSw, "男", LocalDate.of(1984, 4, 10), "13800138007", "技术与价格评审专家");
        SysUser uMgr = saveUser("manager", pwd, "张明远", "REGION_MANAGER", "销售处", rSw, "男", LocalDate.of(1986, 8, 22), "13800138002", "西南片区负责人");
        SysUser uSales = saveUser("sales", pwd, "刘思涵", "SALES", "销售处", rSw, "女", LocalDate.of(1995, 3, 11), "13800138003", "高级营销经理");
        SysUser uSales2 = saveUser("sales2", pwd, "周凯文", "SALES", "成套处", rEc, "男", LocalDate.of(1993, 11, 4), "13800138004", "成套项目经理");
        SysUser uSvc = saveUser("service", pwd, "赵铁柱", "SERVICE_ENGINEER", "售后服务部", rSw, "男", LocalDate.of(1989, 7, 19), "13800138005", "高级售后工程师");
        saveUser("foreign", pwd, "林嘉禾", "REGION_MANAGER", "外贸处", rOs, "女", LocalDate.of(1990, 2, 14), "13800138006", "外贸片区经理");

        // 3. 客户与关键人物
        Customer c1 = saveCustomer("华能重庆珞璜发电有限责任公司", "重庆市江津区珞璜镇工业园A区", rSw, "火电能源", "央企", "023-65881001", "重庆市江津区珞璜镇1号", "023-65881000", "AAA", "长期战略大客户，年采购锅炉给水泵及备件超600万，信用优良");
        Customer c2 = saveCustomer("中石化镇海炼化分公司", "浙江省宁波市镇海区蛟川街道", rEc, "石油化工", "央企", "0574-86442001", "宁波市镇海区石化大道88号", "0574-86442000", "AAA", "核心石化流程泵客户，对API610标准与耐腐蚀材质要求严格");
        Customer c3 = saveCustomer("宝武钢铁集团武汉钢铁有限公司", "湖北省武汉市青山区厂前街", rNc, "冶金钢铁", "国企", "027-86893001", "武汉市青山区冶金大道16号", "027-86893000", "AA", "高压除鳞泵主力客户，回款周期90天");
        Customer c4 = saveCustomer("重庆涪陵化工新材料有限公司", "重庆市涪陵区白涛化工园区", rSw, "精细化工", "民营", "023-72884001", "重庆市涪陵区白涛镇工业大道9号", "023-72884000", "A", "成长型客户，偏好高性价比现货与呆滞降库替代方案");

        saveContact(c1, "周永康", "男", LocalDate.of(1975, 4, 12), "设备部部长", "13983001122", "决策者", "zhouyk@huaneng-cq.cn", "重点关注锅炉给水泵可靠性与交付周期");
        saveContact(c1, "陈小燕", "女", LocalDate.of(1988, 9, 3), "采购主管", "13983001123", "部门主管", "chenxy@huaneng-cq.cn", "负责招标文件审核与付款对账");
        saveContact(c2, "吴建华", "男", LocalDate.of(1978, 12, 5), "炼油工程处总工", "13757402211", "决策者", "wujh@sinopec-zh.cn", "API610技术规范把关人");
        saveContact(c3, "郑国强", "男", LocalDate.of(1981, 6, 18), "动力厂厂长", "13627203344", "决策者", "zhenggq@baowu-wh.cn", "高压除鳞泵技改项目负责人");
        saveContact(c4, "何志明", "男", LocalDate.of(1984, 1, 25), "生产副总", "13594104455", "决策者", "hezm@flchem.cn", "对交期敏感，愿意接受现货降库机型");

        // 4. 产品目录（单体设备 / 备品备件 / 设备成套，含呆滞库）
        Product p1 = saveProduct("SINGLE_PUMP", "DG360-185×10 高压锅炉给水泵", "DG360-185X10", 200.0, 2800.0, 360.0, 1850.0, "2Cr13不锈钢", 1.2, 19.5, "多级节段式离心泵，适用于300MW火电机组", new BigDecimal("680000"), 4200.0, 45, "DG系列锅炉给水泵技术样本.pdf", 3, false, null);
        Product p2 = saveProduct("SINGLE_PUMP", "ZA150-315 石油化工流程泵", "ZA150-315-316L", 150.0, 110.0, 260.0, 125.0, "316L不锈钢", 0.6, 2.5, "符合API610标准，单级悬臂式化工流程泵", new BigDecimal("185000"), 860.0, 30, "ZA化工流程泵样本.pdf", 5, true, new BigDecimal("132000"));
        Product p3 = saveProduct("SINGLE_PUMP", "DY200-150×6 高压除鳞多级泵", "DY200-150X6", 200.0, 1250.0, 200.0, 900.0, "双相不锈钢2205", 0.8, 12.0, "热轧产线高压除鳞专用卧式多级泵", new BigDecimal("495000"), 3100.0, 40, "DY高压除鳞泵手册.pdf", 2, true, new BigDecimal("368000"));
        Product p4 = saveProduct("COMPLETE_SET", "300MW火电给水泵成套机组", "CQ-SET-300MW", 250.0, 3200.0, 420.0, 1920.0, "ZG1Cr13+钛合金密封", 1.5, 21.0, "含主泵、前置泵、液力偶合器、润滑油站及PLC控制柜", new BigDecimal("1850000"), 11500.0, 75, "成套给水泵机组技术协议.pdf", 1, false, null);
        Product p5 = saveProduct("COMPLETE_SET", "石化高压加氢进料成套系统", "CQ-HYD-180", 125.0, 450.0, 180.0, 680.0, "316L+硬质合金", 1.0, 8.5, "撬装式成套系统，带在线状态监测仪表", new BigDecimal("960000"), 5400.0, 60, "撬装成套技术手册.pdf", 2, true, new BigDecimal("740000"));
        Product p6 = saveProduct("SPARE_PART", "双端面集装式机械密封组件", "MS-150-316L", 150.0, 0.0, 260.0, 125.0, "碳化硅/316L", 0.6, 3.0, "适配ZA150系列石化流程泵，耐高温腐蚀", new BigDecimal("28000"), 24.0, 7, "机封安装图.pdf", 14, true, new BigDecimal("19500"));
        Product p7 = saveProduct("SPARE_PART", "DG360高精度平衡盘与平衡环套装", "BP-DG360-2CR13", 200.0, 0.0, 360.0, 1850.0, "2Cr13氮化处理", 1.2, 19.5, "DG360给水泵核心易损备件，原厂精密动平衡", new BigDecimal("42000"), 68.0, 10, "平衡盘装配说明.pdf", 9, true, new BigDecimal("29800"));
        Product p8 = saveProduct("SPARE_PART", "SKF重载角接触轴承总成", "BRG-7318BECBM", 180.0, 0.0, 200.0, 900.0, "高碳铬轴承钢", 0.5, 12.0, "高压除鳞泵与多级泵驱动端重载轴承组", new BigDecimal("18500"), 18.0, 5, "轴承选型卡片.pdf", 18, false, null);

        // 5. 4.4 分部门价格本（销售处 / 成套处 / 外贸处 独立维护）
        savePrice(p1, "销售处", new BigDecimal("680000"), new BigDecimal("635000"), "火电直供指导价");
        savePrice(p1, "成套处", new BigDecimal("655000"), new BigDecimal("615000"), "成套集成内部结算价");
        savePrice(p1, "外贸处", new BigDecimal("748000"), new BigDecimal("700000"), "出口含海运包装与英文认证价");
        savePrice(p2, "销售处", new BigDecimal("185000"), new BigDecimal("162000"), "国内石化标准价");
        savePrice(p2, "外贸处", new BigDecimal("210000"), new BigDecimal("188000"), "API610出口价");
        savePrice(p4, "成套处", new BigDecimal("1850000"), new BigDecimal("1720000"), "成套主推价");
        savePrice(p6, "销售处", new BigDecimal("28000"), new BigDecimal("24000"), "售后备件标准价");

        // 6. 4.2.1 客户来访
        saveVisit(c1, "周永康、陈小燕", "13983001122", LocalDate.now().minusDays(12), "考察300MW机组给水泵大修及成套替换方案", "张明远", "客户对重泵高压平衡鼓技术高度认可，拟于下月启动招标");
        saveVisit(c2, "吴建华", "13757402211", LocalDate.now().minusDays(6), "审核ZA150-315化工流程泵耐腐蚀试验台测试", "周凯文", "现场水力性能与振动指标全部优于API610标准");
        saveVisit(c4, "何志明", "13594104455", LocalDate.now().minusDays(2), "洽谈新产线化工流程泵紧急供货及降库选型", "刘思涵", "对库存呆滞机ZA150-315特价与7天快交表现出强烈意向");

        // 7. 4.2.2 销售机会 & 跟踪记录
        SalesOpportunity o1 = saveOpp("OPP-20261101", "珞璜电厂#2机组给水泵成套改造项目", c1, false, "周永康", "13983001122", new BigDecimal("1850000"), LocalDate.now().plusDays(25), "老客户技改", "成套处", rSw, "华东片区", "刘思涵,周凯文", "TRACKING", "需要1套300MW给水泵成套机组，要求带在线振动温度监控", "刘思涵");
        SalesOpportunity o2 = saveOpp("OPP-20261118", "涪陵化工二期流程泵紧急替代采购", c4, false, "何志明", "13594104455", new BigDecimal("264000"), LocalDate.now().plusDays(12), "客户来访", "销售处", rSw, "", "刘思涵", "TRACKING", "需要2台DN150、流量250-280m3/h、扬程120-130m、316L耐腐蚀流程泵，交期越快越好", "刘思涵");
        SalesOpportunity o3 = saveOpp("OPP-20261202", "华北某大型煤化工高压泵潜在项目", null, true, "马工", "13811009988", new BigDecimal("920000"), LocalDate.now().plusDays(60), "展会线索", "销售处", rNc, "西南片区", "张明远", "SUBMITTED", "初期沟通阶段，客户名称待设计院确认后补录正式档案", "张明远");
        SalesOpportunity o4 = saveOpp("OPP-20261206", "东南亚电厂出口备品备件框架采购", c2, false, "吴建华", "13757402211", new BigDecimal("420000"), LocalDate.now().plusDays(40), "外贸转介", "外贸处", rOs, "", "", "DRAFT", "草稿状态，可演示编辑/删除/提交锁定流程", "林嘉禾");

        saveOppTrack(o1, "刘思涵", "技术澄清", "完成300MW给水泵成套机组技术协议初稿对接，确认入口压力1.5MPa与PLC通讯协议。", "本周五提交正式报价并准备投标文件");
        saveOppTrack(o1, "周凯文", "商务交流", "成套处协同核算整体成本，确认可附赠1套在线状态采集传感器模块提升竞争优势。", "约见周永康部长敲定付款节点");
        saveOppTrack(o2, "刘思涵", "降库推荐", "通过4.2.5呆滞库匹配推荐2台ZA150-315-316L现货，客户认可降库价¥13.2万/台。", "本周确认锁定降库并起草合同");

        // 8. 4.2.4 销售报价 & 4.2.6 投标管理
        SalesQuote q1 = new SalesQuote();
        q1.setQuoteCode("QT-20261125-01");
        q1.setOpportunityId(o1.getId());
        q1.setOpportunityName(o1.getOppName());
        q1.setCustomerName(c1.getCustomerName());
        q1.setDeptName("成套处");
        q1.setItemsJson("[{\"productId\":" + p4.getId() + ",\"name\":\"300MW火电给水泵成套机组\",\"model\":\"CQ-SET-300MW\",\"qty\":1,\"unitPrice\":1850000}]");
        q1.setTotalAmount(new BigDecimal("1850000"));
        q1.setDiscountRate(0.96);
        q1.setFinalAmount(new BigDecimal("1776000"));
        q1.setValidUntil(LocalDate.now().plusDays(30));
        q1.setCreatorName("周凯文");
        quoteRepo.save(q1);

        BidRecord b1 = new BidRecord();
        b1.setBidCode("BID-20261128-01");
        b1.setTargetCompany(c1.getCustomerName());
        b1.setOpportunityId(o1.getId());
        b1.setOpportunityName(o1.getOppName());
        b1.setBidDate(LocalDate.now().plusDays(5));
        b1.setBidPrice(new BigDecimal("1776000"));
        b1.setBidDocName("重泵-珞璜电厂300MW给水泵成套投标文件_v2.pdf");
        b1.setApprovalStatus("APPROVED");
        b1.setApproverName("殷佳斌");
        b1.setApprovalComment("技术方案完备，价格符合成套处底线要求，同意盖章投标");
        b1.setBidResult("PENDING");
        b1.setCreatorName("刘思涵");
        bidRepo.save(b1);

        // 9. 4.3 合同管理 + 审批流 + 执行动态
        SalesContract ht1 = new SalesContract();
        ht1.setContractCode("HT-2026-001");
        ht1.setContractName("华能珞璜电厂#1机组高压给水泵供货合同");
        ht1.setCustomerId(c1.getId());
        ht1.setCustomerName(c1.getCustomerName());
        ht1.setDeptName("销售处");
        ht1.setRegionId(rSw.getId());
        ht1.setRegionName(rSw.getRegionName());
        ht1.setTotalAmount(new BigDecimal("1360000"));
        ht1.setSignedDate(LocalDate.now().minusDays(75));
        ht1.setDeliveryDate(LocalDate.now().plusDays(15));
        ht1.setItemsJson("[{\"name\":\"DG360-185×10 高压锅炉给水泵\",\"qty\":2,\"price\":680000}]");
        ht1.setTechTerms("执行GB/T 3215及电力行业标准，质保期18个月，含现场指导安装调试");
        ht1.setApprovalStatus("APPROVED");
        ht1.setCurrentStepIndex(3);
        ht1.setExecutionStatus("ASSEMBLY");
        ht1.setDesignProgress(100);
        ht1.setProcurementProgress(100);
        ht1.setMachiningProgress(95);
        ht1.setAssemblyProgress(70);
        ht1.setExecutionNote("主轴与叶轮转子动平衡已验收通过，正在总装试车台准备水压试验");
        ht1.setCreatorName("刘思涵");
        ht1 = contractRepo.save(ht1);
        saveApprovalNode(ht1.getId(), 1, "片区经理初审", "张明远", "REGION_MANAGER", "APPROVED", "客户资信AAA，价格合规");
        saveApprovalNode(ht1.getId(), 2, "技术与价格评审", "李建国", "TECH_REVIEWER", "APPROVED", "交期满足总装排产计划");
        saveApprovalNode(ht1.getId(), 3, "市场部总监终审", "殷佳斌", "ADMIN", "APPROVED", "同意签订执行");

        SalesContract ht2 = new SalesContract();
        ht2.setContractCode("HT-2026-002");
        ht2.setContractName("中石化镇海炼化API610化工泵成套合同");
        ht2.setCustomerId(c2.getId());
        ht2.setCustomerName(c2.getCustomerName());
        ht2.setDeptName("成套处");
        ht2.setRegionId(rEc.getId());
        ht2.setRegionName(rEc.getRegionName());
        ht2.setTotalAmount(new BigDecimal("960000"));
        ht2.setSignedDate(LocalDate.now().minusDays(40));
        ht2.setDeliveryDate(LocalDate.now().plusDays(35));
        ht2.setItemsJson("[{\"name\":\"石化高压加氢进料成套系统\",\"qty\":1,\"price\":960000}]");
        ht2.setTechTerms("严格执行API610第11版标准，附带远程振动/温度采集变送器");
        ht2.setApprovalStatus("APPROVED");
        ht2.setCurrentStepIndex(3);
        ht2.setExecutionStatus("MACHINING");
        ht2.setDesignProgress(100);
        ht2.setProcurementProgress(85);
        ht2.setMachiningProgress(60);
        ht2.setAssemblyProgress(15);
        ht2.setExecutionNote("316L泵体铸件已进厂超声波探伤合格，进入数控精加工");
        ht2.setCreatorName("周凯文");
        ht2 = contractRepo.save(ht2);
        saveApprovalNode(ht2.getId(), 1, "片区经理初审", "陈志强", "REGION_MANAGER", "APPROVED", "同意");
        saveApprovalNode(ht2.getId(), 2, "技术与价格评审", "李建国", "TECH_REVIEWER", "APPROVED", "同意");
        saveApprovalNode(ht2.getId(), 3, "市场部总监终审", "殷佳斌", "ADMIN", "APPROVED", "同意签订");

        SalesContract ht3 = new SalesContract();
        ht3.setContractCode("HT-2026-003");
        ht3.setContractName("宝武武汉钢铁高压除鳞泵技改合同");
        ht3.setCustomerId(c3.getId());
        ht3.setCustomerName(c3.getCustomerName());
        ht3.setDeptName("销售处");
        ht3.setRegionId(rNc.getId());
        ht3.setRegionName(rNc.getRegionName());
        ht3.setTotalAmount(new BigDecimal("495000"));
        ht3.setSignedDate(LocalDate.now().minusDays(5));
        ht3.setDeliveryDate(LocalDate.now().plusDays(45));
        ht3.setItemsJson("[{\"name\":\"DY200-150×6 高压除鳞多级泵\",\"qty\":1,\"price\":495000}]");
        ht3.setTechTerms("热轧产线停机窗口48小时内完成现场对中调试");
        ht3.setApprovalStatus("IN_APPROVAL");
        ht3.setCurrentStepIndex(2);
        ht3.setExecutionStatus("NOT_STARTED");
        ht3.setExecutionNote("待审批完成后下发设计任务书");
        ht3.setCreatorName("张明远");
        ht3 = contractRepo.save(ht3);
        saveApprovalNode(ht3.getId(), 1, "片区经理初审", "王海峰", "REGION_MANAGER", "APPROVED", "客户急需备机，建议加急审批");
        saveApprovalNode(ht3.getId(), 2, "技术与价格评审", "李建国", "TECH_REVIEWER", "PENDING", null);
        saveApprovalNode(ht3.getId(), 3, "市场部总监终审", "殷佳斌", "ADMIN", "PENDING", null);

        // 10. 4.5 应收账计划与回款（含一笔已逾期、一笔即将到期，便于展示提醒与自动消账）
        savePlan(ht1, "首付款(30%)", new BigDecimal("408000"), new BigDecimal("408000"), LocalDate.now().minusDays(65), "PAID", "已按期电汇到账");
        savePlan(ht1, "进度款(40%)", new BigDecimal("544000"), new BigDecimal("300000"), LocalDate.now().minusDays(10), "OVERDUE", "尚余24.4万逾期，需催收");
        savePlan(ht1, "发货验收款(20%)", new BigDecimal("272000"), BigDecimal.ZERO, LocalDate.now().plusDays(10), "UNPAID", "15日内即将到期提醒");
        savePlan(ht1, "质保金(10%)", new BigDecimal("136000"), BigDecimal.ZERO, LocalDate.now().plusDays(180), "UNPAID", "质保期满结算");

        savePlan(ht2, "预付款(30%)", new BigDecimal("288000"), new BigDecimal("288000"), LocalDate.now().minusDays(30), "PAID", "已到账");
        savePlan(ht2, "投料进度款(40%)", new BigDecimal("384000"), BigDecimal.ZERO, LocalDate.now().minusDays(3), "OVERDUE", "已逾期3天，待客户财务走款");
        savePlan(ht2, "尾款(30%)", new BigDecimal("288000"), BigDecimal.ZERO, LocalDate.now().plusDays(45), "UNPAID", "货到验收付款");

        ReceivablePayment pay1 = new ReceivablePayment();
        pay1.setContractId(ht1.getId());
        pay1.setContractCode(ht1.getContractCode());
        pay1.setCustomerName(ht1.getCustomerName());
        pay1.setAmount(new BigDecimal("708000"));
        pay1.setPaymentDate(LocalDate.now().minusDays(20));
        pay1.setPaymentMethod("银行电汇");
        pay1.setVoucherNo("PZ-20261118-01");
        pay1.setOperatorName("刘思涵");
        pay1.setOffsetDetail("首付款(30%)消账¥408000；进度款(40%)消账¥300000");
        paymentRepo.save(pay1);

        ReceivablePayment pay2 = new ReceivablePayment();
        pay2.setContractId(ht2.getId());
        pay2.setContractCode(ht2.getContractCode());
        pay2.setCustomerName(ht2.getCustomerName());
        pay2.setAmount(new BigDecimal("288000"));
        pay2.setPaymentDate(LocalDate.now().minusDays(30));
        pay2.setPaymentMethod("银行电汇");
        pay2.setVoucherNo("PZ-20261125-02");
        pay2.setOperatorName("周凯文");
        pay2.setOffsetDetail("预付款(30%)消账¥288000");
        paymentRepo.save(pay2);

        // 11. 4.6 售后服务、4S设备台账、保养计划、经验库、返厂泵、远程IoT
        EquipmentArchive eq1 = saveEquip("CQ-PUMP-2026-001", "高压锅炉给水泵", "珞璜#1机主给水泵A", "DG360-185X10", ht1, LocalDate.now().minusDays(120), LocalDate.now().plusDays(420), "华能珞璜电厂1号汽机房0米层", "额定流量360m³/h,扬程1850m,转速2980rpm", "2Cr13平衡盘,集装式机封,SKF轴承", "运行平稳，累计2100小时例行紧固过一次机封压盖", "丹东克隆密封厂", "KL-150-D", "RUNNING");
        EquipmentArchive eq2 = saveEquip("CQ-PUMP-2026-002", "石化流程泵", "镇海炼化加氢进料泵B", "ZA150-315-316L", ht2, LocalDate.now().minusDays(260), LocalDate.now().plusDays(100), "镇海炼化加氢车间二区", "额定流量260m³/h,扬程125m,介质温度145℃", "316L叶轮,双端面机封", "曾出现过轻微机封渗漏，已通过调节冲洗液压力排除", "博格曼密封", "BG-M7N", "ALARM");

        ServiceTicket t1 = new ServiceTicket();
        t1.setTicketCode("AS-20261201-01");
        t1.setServiceType("FAULT_HANDLING");
        t1.setContractId(ht2.getId());
        t1.setContractCode(ht2.getContractCode());
        t1.setCustomerId(c2.getId());
        t1.setCustomerName(c2.getCustomerName());
        t1.setPaymentPlan("按合同质保条款执行");
        t1.setEquipmentNo(eq2.getEquipmentNo());
        t1.setEquipmentModel(eq2.getModelCode());
        t1.setFaultDesc("加氢进料泵B运行中驱动端轴承温度升至78℃，伴随轻微高频振动（5.2mm/s）");
        t1.setRequestAttachment("镇海炼化现场振动频谱截图.pdf");
        t1.setRepairPlanAttachment("轴承对中复核及机封冲洗排查方案.docx");
        t1.setWarrantyApprovalStatus("NOT_REQUIRED");
        t1.setAssigneeName("赵铁柱");
        t1.setStatus("IN_PROGRESS");
        t1.setCreatorName("刘思涵");
        t1 = ticketRepo.save(t1);

        ServiceTrackLog stl = new ServiceTrackLog();
        stl.setTicketId(t1.getId());
        stl.setOperatorName("赵铁柱");
        stl.setProgressNote("已抵达镇海炼化现场，红外测温确认驱动端轴承76℃，联轴器径向跳动偏大0.12mm，正在激光重新对中。");
        stl.setReplacedParts("拟更换联轴器弹性垫与润滑油");
        serviceTrackRepo.save(stl);

        ServiceTicket t2 = new ServiceTicket();
        t2.setTicketCode("AS-20261205-02");
        t2.setServiceType("FREE_WARRANTY");
        t2.setContractId(ht1.getId());
        t2.setContractCode(ht1.getContractCode());
        t2.setCustomerId(c1.getId());
        t2.setCustomerName(c1.getCustomerName());
        t2.setPaymentPlan("申请无偿三包（待领导审核）");
        t2.setEquipmentNo(eq1.getEquipmentNo());
        t2.setEquipmentModel(eq1.getModelCode());
        t2.setFaultDesc("平衡盘回水管路压力偏高，申请原厂技术员免费检查间隙");
        t2.setRequestAttachment("珞璜电厂三包服务联系函.pdf");
        t2.setWarrantyApprovalStatus("PENDING");
        t2.setStatus("PENDING_APPROVAL");
        t2.setCreatorName("张明远");
        ticketRepo.save(t2);

        ReturnPumpRecord rp1 = new ReturnPumpRecord();
        rp1.setPumpNo("RP-2026-089");
        rp1.setContractId(ht1.getId());
        rp1.setContractCode(ht1.getContractCode());
        rp1.setCustomerName(c1.getCustomerName());
        rp1.setPumpModel("DG360-185X10");
        rp1.setQuantity(1);
        rp1.setTechTerms("返厂大修恢复原出厂水力性能与动平衡G2.5等级");
        rp1.setPaymentStatus("有偿大修首付款已到账");
        rp1.setInstallDrawing("DG360-总装安装图-A2.dwg");
        rp1.setPackingList("DG360-装箱清单-2026.xlsx");
        rp1.setPartsConfig("主轴×1、2Cr13叶轮×10、导叶×10、平衡盘套装×1、SKF轴承组×2、机械密封×2");
        rp1.setReturnDate(LocalDate.now().minusDays(18));
        rp1.setReturnReason("运行满30000小时叶轮口环磨损导致扬程下降");
        rp1.setReplacePartsList("叶轮口环×10、平衡盘套装×1、机械密封×2");
        rp1.setDisassemblyReport("DG360-089拆解检测报告.pdf");
        rp1.setOperationPlan("运行部2026-12月第2批急修计划");
        rp1.setAssemblyTime(LocalDate.now().plusDays(3));
        rp1.setExpectedShipDate(LocalDate.now().plusDays(7));
        rp1.setRepairStatus("ASSEMBLING");
        returnPumpRepo.save(rp1);

        saveMaintPlan("MODEL_CATEGORY", "高压锅炉给水泵", "DG系列高压锅炉给水泵标准保养计划", 90, LocalDate.now().plusDays(8), "每90天检查平衡盘窜量、复核联轴器激光对中、化验润滑油水分并清洗滤网", "平衡盘垫片、润滑油滤芯、O型密封圈");
        saveMaintPlan("MODEL_CATEGORY", "石化流程泵", "ZA系列石化流程泵季度维保计划", 90, LocalDate.now().plusDays(25), "检查API610双端面机封冲洗液压力、监测轴承温度与壳体振动频谱", "碳化硅动静环、FPM密封圈");
        saveMaintPlan("SPECIFIC_EQUIPMENT", eq2.getEquipmentNo(), eq2.getEquipmentName() + "专项巡检", 30, LocalDate.now().minusDays(2), "针对高温介质工况每月专项排查驱动端轴承温升与机封渗漏", "双端面集装机封组件(MS-150-316L)");

        saveExp("DG360给水泵平衡盘窜量超标及回水压力升高排查", "高压锅炉给水泵", "DG360-185X10", "平衡管压力持续升高超过0.8MPa，泵体尾部轻微异响，轴向窜动增大", "锅炉水含微量杂质导致平衡盘与平衡环端面拉伤磨损，泄漏量激增", "1.停机测量转子总窜量；2.拆检更换2Cr13氮化平衡盘套装；3.清洗前置过滤器并将平衡间隙调整至0.15-0.20mm。", "BP-DG360-2CR13 平衡盘套装", "赵铁柱");
        saveExp("ZA150石化流程泵轴承过热与高频振动处置方案", "石化流程泵", "ZA150-315-316L", "驱动端轴承温度超过75℃，振动速度大于4.5mm/s，伴随高频异响", "热态管路应力引起联轴器热对中偏移，叠加轴承润滑脂老化或机封干磨", "1.停机做冷态/热态补偿激光对中（径向≤0.05mm）；2.检查轴承游隙并更换SKF重载轴承总成；3.核验PLAN53B冲洗液压力高于密封腔0.15MPa。", "BRG-7318BECBM 轴承总成、MS-150-316L 集装机封", "赵铁柱");
        saveExp("高压除鳞泵入口汽蚀与出口压力波动处理", "高压除鳞泵", "DY200-150X6", "出口压力剧烈脉动，泵入口发出噼啪爆裂声，流量不足", "入口滤网堵塞或水箱液位偏低导致有效汽蚀余量NPSHa低于必需值", "1.清洗入口Y型过滤器；2.提升前置增压泵出口压力至0.6MPa以上；3.检查首级叶轮汽蚀剥落情况必要时更换。", "首级抗汽蚀双相钢叶轮、入口滤网", "赵铁柱");

        // 远程设备状态采集配置 + 时序数据（含正常与报警点）
        IotDeviceConfig ic1 = saveIotCfg("华能珞璜电厂/1号汽机房/主给水泵A", c1.getCustomerName(), eq1.getEquipmentNo(), eq1.getEquipmentName(), "MTR-LH-FLOW-01", "FLOW", "m³/h", "PT_LH_001", "出口主流量", "REAL", null, 300.0, 400.0, "火电给水泵监测模型", 358.6, "NORMAL");
        IotDeviceConfig ic2 = saveIotCfg("华能珞璜电厂/1号汽机房/主给水泵A", c1.getCustomerName(), eq1.getEquipmentNo(), eq1.getEquipmentName(), "MTR-LH-PRES-02", "PRESSURE", "MPa", "PT_LH_002", "出口母管压力", "REAL", null, 16.0, 20.5, "火电给水泵监测模型", 18.9, "NORMAL");
        IotDeviceConfig ic3 = saveIotCfg("镇海炼化/加氢车间二区/进料泵B", c2.getCustomerName(), eq2.getEquipmentNo(), eq2.getEquipmentName(), "MTR-ZH-TEMP-01", "TEMPERATURE", "℃", "PT_ZH_001", "驱动端轴承温度", "REAL", null, 20.0, 75.0, "石化高温泵预警模型", 78.4, "ALARM");
        IotDeviceConfig ic4 = saveIotCfg("镇海炼化/加氢车间二区/进料泵B", c2.getCustomerName(), eq2.getEquipmentNo(), eq2.getEquipmentName(), "MTR-ZH-VIB-02", "VIBRATION", "mm/s", "PT_ZH_002", "轴承座水平振动", "REAL", null, 0.0, 4.5, "石化高温泵预警模型", 5.2, "ALARM");
        IotDeviceConfig ic5 = saveIotCfg("华能珞璜电厂/1号汽机房/主给水泵A", c1.getCustomerName(), eq1.getEquipmentNo(), eq1.getEquipmentName(), "MTR-LH-EFF-V1", "CURRENT", "%", "PT_LH_EFF", "机组综合运行效率(虚点)", "VIRTUAL", "(PT_LH_001 * PT_LH_002) / 36.7 * 0.85", 72.0, 95.0, "火电给水泵监测模型", 84.2, "NORMAL");

        // 先写入近5天历史遥测数据（每天2个采样点），用于体现“按天聚合”与“按小时聚合”的真实趋势差异
        double[] histFlow = {345.2, 348.6, 350.4, 353.8, 356.1};
        double[] histPres = {18.1, 18.3, 18.4, 18.6, 18.7};
        double[] histTemp = {59.5, 61.8, 63.6, 65.4, 67.2};
        double[] histVib  = {2.3, 2.5, 2.7, 2.9, 3.1};
        for (int d = 5; d >= 1; d--) {
            LocalDate day = LocalDate.now().minusDays(d);
            int idx = 5 - d;
            LocalDateTime am = day.atTime(10, 0);
            LocalDateTime pm = day.atTime(16, 0);
            saveTelemetry(ic1, histFlow[idx] - 1.2, false, null, am);
            saveTelemetry(ic1, histFlow[idx] + 1.2, false, null, pm);
            saveTelemetry(ic2, histPres[idx] - 0.1, false, null, am);
            saveTelemetry(ic2, histPres[idx] + 0.1, false, null, pm);
            saveTelemetry(ic3, histTemp[idx] - 0.6, false, null, am);
            saveTelemetry(ic3, histTemp[idx] + 0.6, false, null, pm);
            saveTelemetry(ic4, histVib[idx] - 0.1, false, null, am);
            saveTelemetry(ic4, histVib[idx] + 0.1, false, null, pm);
        }

        // 再写入最近8小时逐小时遥测数据（含正常与越限报警点）
        double[] flowVals = {352.1, 355.4, 360.2, 358.8, 361.5, 356.9, 359.0, 358.6};
        double[] presVals = {18.6, 18.7, 19.0, 18.8, 19.1, 18.8, 18.9, 18.9};
        double[] tempVals = {66.2, 68.5, 70.1, 72.4, 74.0, 75.8, 77.2, 78.4};
        double[] vibVals = {3.1, 3.3, 3.6, 3.9, 4.2, 4.6, 4.9, 5.2};
        for (int i = 0; i < 8; i++) {
            LocalDateTime ts = LocalDateTime.now().minusHours(8 - i);
            saveTelemetry(ic1, flowVals[i], false, null, ts);
            saveTelemetry(ic2, presVals[i], false, null, ts);
            saveTelemetry(ic3, tempVals[i], tempVals[i] > 75.0, tempVals[i] > 75.0 ? "驱动端轴承温度超过上限(" + tempVals[i] + "℃ > 75.0)" : null, ts);
            saveTelemetry(ic4, vibVals[i], vibVals[i] > 4.5, vibVals[i] > 4.5 ? "轴承座水平振动超过上限(" + vibVals[i] + "mm/s > 4.5)" : null, ts);
        }

        // 12. 4.7 公司信息发布 & 4.8 日常管理（去向、周报）
        saveNotice("2026年第四季度呆滞库存专项降库激励政策通知", "POLICY", "销售人员推荐呆滞库存产品签约成功，提成系数上浮1.8倍，优先保障发运。", "为加快盘活公司呆滞整泵及备品备件库存，自2026年12月起，凡通过营销一体化系统4.2.5降库模块成功匹配并签订合同的业务人员，享受专项降库奖励。", "2026Q4降库激励细则.pdf", "市场部内勤", "殷佳斌");
        saveNotice("CQ-HYD-180 新一代撬装式高压加氢进料成套机组产品白皮书", "NEW_PRODUCT", "集成在线振动温度传感器与智能防汽蚀控制算法，效率提升4.2%。", "本系列产品面向大型炼化企业加氢裂化装置，全系列满足API610第11版规范，可直接对接重泵远程IoT状态监视平台。", "CQ-HYD-180白皮书.pdf", "技术研发中心", "李建国");
        saveNotice("营销及服务一体化系统AI智能选型与合同审批操作培训课件", "TRAINING", "涵盖商机跨片区传递、呆滞库AI推荐、回款自动消账与4S工单闭环。", "请各片区营销经理及售后工程师于本周五前完成系统操作演练，熟练运用AI助手进行客户工况选型和商机赢率分析。", "一体化系统操作手册_v1.0.pptx", "市场部内勤", "殷佳斌");

        saveWhereabouts(uSales, LocalDate.now(), "重庆市涪陵区白涛化工园区", "拜访涪陵化工何志明副总，推进ZA150呆滞降库方案", "涪陵白涛工业园", "CLIENT_VISIT", "客户意向强烈");
        saveWhereabouts(uSales2, LocalDate.now(), "宁波镇海炼化项目部", "协调HT-2026-002成套合同投料进度款回款", "宁波镇海", "BUSINESS_TRIP", "预计本周内走款");
        saveWhereabouts(uSvc, LocalDate.now(), "镇海炼化加氢车间二区", "处理AS-20261201-01轴承温升与振动工单", "镇海炼化现场", "SITE_SERVICE", "激光对中调试中");
        saveWhereabouts(uMgr, LocalDate.now(), "重泵公司市场部本部", "审批西南片区商机与三包售后工单", "重泵公司A栋302", "IN_OFFICE", "全天在岗");

        WeeklyReport wr1 = new WeeklyReport();
        wr1.setUserId(uSales.getId());
        wr1.setUserName(uSales.getRealName());
        wr1.setRegionName(rSw.getRegionName());
        wr1.setWeekLabel("2026年第49周（12.01-12.07）");
        wr1.setThisWeekSummary("1.完成华能珞璜电厂300MW成套项目投标文件盖章审批；\n2.拜访涪陵化工，通过AI智能选型成功匹配2台ZA150呆滞库存；\n3.催收HT-2026-001进度款到账30万元。");
        wr1.setNextWeekPlan("1.参加珞璜电厂开标并跟进评标结果；\n2.锁定涪陵化工降库产品并起草正式销售合同；\n3.跟进HT-2026-001剩余24.4万逾期款项。");
        wr1.setIssues("涪陵化工希望将质保期延长至18个月，需成套/售后部确认。");
        wr1.setLeaderComment("降库推进扎实，下周重点紧盯珞璜开标与逾期回款。");
        wr1.setReviewedBy("张明远");
        wr1.setReviewedAt(LocalDateTime.now().minusDays(1));
        wr1.setStatus("REVIEWED");
        reportRepo.save(wr1);

        WeeklyReport wr2 = new WeeklyReport();
        wr2.setUserId(uSvc.getId());
        wr2.setUserName(uSvc.getRealName());
        wr2.setRegionName(rSw.getRegionName());
        wr2.setWeekLabel("2026年第49周（12.01-12.07）");
        wr2.setThisWeekSummary("1.响应镇海炼化加氢泵B高温振动报警，完成现场频谱诊断；\n2.沉淀3条4S典型故障经验入库；\n3.跟进返厂大修泵RP-2026-089装配进度。");
        wr2.setNextWeekPlan("1.完成镇海炼化激光对中与试运行验收并提交片区领导回访；\n2.前往珞璜电厂核查平衡盘回水压力。");
        wr2.setIssues("建议在镇海现场常备1套MS-150-316L呆滞库机封备件。");
        wr2.setStatus("SUBMITTED");
        reportRepo.save(wr2);

        // AI默认配置
        if (aiConfigRepo.count() == 0) {
            AiConfig cfg = new AiConfig();
            cfg.setProviderName("OpenAI兼容接口（DeepSeek / 通义千问 / 智谱）");
            cfg.setApiBaseUrl("https://api.deepseek.com/v1");
            cfg.setModelName("deepseek-chat");
            cfg.setApiKey("");
            cfg.setEnabled(true);
            cfg.setTemperature(0.3);
            aiConfigRepo.save(cfg);
        }

        log.info("演示数据初始化完成！");
    }

    private void ensureTechReviewerAndSyncNodes() {
        if (userRepo.findByUsername("tech").isEmpty()) {
            SalesRegion defaultRegion = regionRepo.findAll().stream().findFirst().orElse(null);
            saveUser("tech", AuthService.sha256("123456"), "李建国", "TECH_REVIEWER", "技术部",
                    defaultRegion, "男", LocalDate.of(1984, 4, 10), "13800138007", "技术与价格评审专家");
            log.info("已自动补录技术评审账号: tech (李建国 / TECH_REVIEWER)");
        }
        List<ContractApprovalNode> allNodes = approvalRepo.findAll();
        for (ContractApprovalNode node : allNodes) {
            if ("技术与价格评审".equals(node.getNodeName())
                    && "PENDING".equals(node.getStatus())
                    && !"TECH_REVIEWER".equals(node.getApproverRole())) {
                node.setApproverName("李建国");
                node.setApproverRole("TECH_REVIEWER");
                approvalRepo.save(node);
            }
        }
    }

    private void ensureHistoricalIotAndSeedPayments() {
        // 1. 若旧库中仅存最近8小时遥测数据（无昨天及更早的历史数据），自动幂等补齐近5天历史遥测，确保天/小时粒度对比明显
        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();
        boolean hasPastDayTelemetry = telemetryRepo.findAll().stream()
                .anyMatch(t -> t.getRecordedAt() != null && t.getRecordedAt().isBefore(startOfToday.minusHours(12)));
        if (!hasPastDayTelemetry) {
            Map<String, IotDeviceConfig> byMeter = new java.util.HashMap<>();
            iotConfigRepo.findAll().forEach(c -> {
                if (c.getMeterId() != null) byMeter.put(c.getMeterId(), c);
            });
            IotDeviceConfig ic1 = byMeter.get("MTR-LH-FLOW-01");
            IotDeviceConfig ic2 = byMeter.get("MTR-LH-PRES-02");
            IotDeviceConfig ic3 = byMeter.get("MTR-ZH-TEMP-01");
            IotDeviceConfig ic4 = byMeter.get("MTR-ZH-VIB-02");
            if (ic1 != null && ic2 != null && ic3 != null && ic4 != null) {
                double[] histFlow = {345.2, 348.6, 350.4, 353.8, 356.1};
                double[] histPres = {18.1, 18.3, 18.4, 18.6, 18.7};
                double[] histTemp = {59.5, 61.8, 63.6, 65.4, 67.2};
                double[] histVib  = {2.3, 2.5, 2.7, 2.9, 3.1};
                for (int d = 5; d >= 1; d--) {
                    LocalDate day = LocalDate.now().minusDays(d);
                    int idx = 5 - d;
                    LocalDateTime am = day.atTime(10, 0);
                    LocalDateTime pm = day.atTime(16, 0);
                    saveTelemetry(ic1, histFlow[idx] - 1.2, false, null, am);
                    saveTelemetry(ic1, histFlow[idx] + 1.2, false, null, pm);
                    saveTelemetry(ic2, histPres[idx] - 0.1, false, null, am);
                    saveTelemetry(ic2, histPres[idx] + 0.1, false, null, pm);
                    saveTelemetry(ic3, histTemp[idx] - 0.6, false, null, am);
                    saveTelemetry(ic3, histTemp[idx] + 0.6, false, null, pm);
                    saveTelemetry(ic4, histVib[idx] - 0.1, false, null, am);
                    saveTelemetry(ic4, histVib[idx] + 0.1, false, null, pm);
                }
                log.info("已为已有数据库幂等补齐近5天远程IoT历史遥测数据");
            }
        }

        // 2. 若旧库中合同 HT-2026-002 缺少对应的28.8万预付款流水，自动补齐
        contractRepo.findAll().stream()
                .filter(c -> "HT-2026-002".equals(c.getContractCode()))
                .findFirst()
                .ifPresent(ht2 -> {
                    if (paymentRepo.findByContractIdOrderByPaymentDateDesc(ht2.getId()).isEmpty()) {
                        ReceivablePayment pay2 = new ReceivablePayment();
                        pay2.setContractId(ht2.getId());
                        pay2.setContractCode(ht2.getContractCode());
                        pay2.setCustomerName(ht2.getCustomerName());
                        pay2.setAmount(new BigDecimal("288000"));
                        pay2.setPaymentDate(LocalDate.now().minusDays(30));
                        pay2.setPaymentMethod("银行电汇");
                        pay2.setVoucherNo("PZ-20261125-02");
                        pay2.setOperatorName("周凯文");
                        pay2.setOffsetDetail("预付款(30%)消账¥288000");
                        paymentRepo.save(pay2);
                        log.info("已为已有数据库幂等补齐 HT-2026-002 的 28.8 万预付款回款流水");
                    }
                });
    }

    private SalesRegion saveRegion(String code, String name, String dept, String mgr, String desc) {
        SalesRegion r = new SalesRegion();
        r.setRegionCode(code); r.setRegionName(name); r.setParentDept(dept); r.setManagerName(mgr); r.setDescription(desc);
        return regionRepo.save(r);
    }

    private SysUser saveUser(String username, String pwdHash, String realName, String role, String dept,
                             SalesRegion r, String gender, LocalDate bd, String phone, String pos) {
        SysUser u = new SysUser();
        u.setUsername(username); u.setPasswordHash(pwdHash); u.setRealName(realName); u.setRole(role);
        u.setDepartment(dept);
        if (r != null) {
            u.setRegionId(r.getId());
            u.setRegionName(r.getRegionName());
        }
        u.setGender(gender); u.setBirthday(bd); u.setPhone(phone); u.setPosition(pos);
        return userRepo.save(u);
    }

    private Customer saveCustomer(String name, String addr, SalesRegion r, String ind, String buyer,
                                  String invPhone, String invAddr, String phone, String credit, String analysis) {
        Customer c = new Customer();
        c.setCustomerName(name); c.setAddress(addr); c.setRegionId(r.getId()); c.setRegionName(r.getRegionName());
        c.setIndustry(ind); c.setBuyerType(buyer); c.setInvoicePhone(invPhone); c.setInvoiceAddress(invAddr);
        c.setContactPhone(phone); c.setCreditRating(credit); c.setCreditAnalysis(analysis);
        return customerRepo.save(c);
    }

    private void saveContact(Customer c, String name, String gender, LocalDate bd, String title,
                             String phone, String level, String email, String remark) {
        CustomerContact ct = new CustomerContact();
        ct.setCustomerId(c.getId()); ct.setName(name); ct.setGender(gender); ct.setBirthday(bd);
        ct.setTitle(title); ct.setPhone(phone); ct.setRoleLevel(level); ct.setEmail(email); ct.setRemark(remark);
        contactRepo.save(ct);
    }

    private Product saveProduct(String cat, String name, String model, Double cal, Double pow, Double flow,
                                Double head, String mat, Double pin, Double pout, String specs,
                                BigDecimal price, Double wt, int cycle, String doc, int stock,
                                boolean stag, BigDecimal stagPrice) {
        Product p = new Product();
        p.setCategory(cat); p.setName(name); p.setModelCode(model); p.setCaliber(cal); p.setMotorPower(pow);
        p.setFlowRate(flow); p.setHead(head); p.setMaterial(mat); p.setInletPressure(pin); p.setOutletPressure(pout);
        p.setSpecs(specs); p.setBasePrice(price); p.setWeight(wt); p.setDeliveryCycleDays(cycle); p.setSampleDoc(doc);
        p.setStockQty(stock); p.setIsStagnant(stag); p.setStagnantPrice(stagPrice); p.setClearanceStatus("AVAILABLE");
        return productRepo.save(p);
    }

    private void savePrice(Product p, String dept, BigDecimal unit, BigDecimal min, String remark) {
        PriceBookItem item = new PriceBookItem();
        item.setProductId(p.getId()); item.setProductName(p.getName()); item.setProductModel(p.getModelCode());
        item.setProductCategory(p.getCategory()); item.setDepartment(dept); item.setUnitPrice(unit);
        item.setMinDiscountPrice(min); item.setEffectiveDate(LocalDate.now().minusDays(30));
        item.setRemark(remark); item.setUpdatedBy("殷佳斌");
        priceBookRepo.save(item);
    }

    private void saveVisit(Customer c, String visitor, String phone, LocalDate date, String purpose, String rec, String summary) {
        CustomerVisit v = new CustomerVisit();
        v.setCustomerId(c.getId()); v.setCompanyName(c.getCustomerName()); v.setRegionName(c.getRegionName());
        v.setIndustry(c.getIndustry()); v.setCompanyAddress(c.getAddress()); v.setArea(c.getRegionName());
        v.setVisitorName(visitor); v.setVisitorPhone(phone); v.setVisitDate(date);
        v.setPurpose(purpose); v.setReceptionUser(rec); v.setSummary(summary);
        visitRepo.save(v);
    }

    private SalesOpportunity saveOpp(String code, String name, Customer c, boolean temp, String ctName, String ctPhone,
                                     BigDecimal amt, LocalDate expDate, String src, String dept, SalesRegion r,
                                     String shared, String assigned, String status, String desc, String creator) {
        SalesOpportunity o = new SalesOpportunity();
        o.setOppCode(code); o.setOppName(name);
        if (c != null) { o.setCustomerId(c.getId()); o.setCustomerName(c.getCustomerName()); }
        else { o.setCustomerName("华北某煤化工拟建项目(临时)"); }
        o.setTemporaryCustomer(temp); o.setContactName(ctName); o.setContactPhone(ctPhone);
        o.setEstimatedAmount(amt); o.setExpectedDate(expDate); o.setSource(src); o.setDeptName(dept);
        o.setOriginRegionId(r.getId()); o.setOriginRegionName(r.getRegionName());
        o.setSharedRegionNames(shared); o.setAssignedUserNames(assigned); o.setStatus(status);
        o.setDemandDesc(desc); o.setCreatorName(creator);
        return oppRepo.save(o);
    }

    private void saveOppTrack(SalesOpportunity o, String tracker, String stage, String content, String nextPlan) {
        OpportunityTrack t = new OpportunityTrack();
        t.setOpportunityId(o.getId()); t.setTrackerName(tracker); t.setStage(stage);
        t.setContent(content); t.setNextPlan(nextPlan);
        trackRepo.save(t);
    }

    private void saveApprovalNode(Long cid, int step, String name, String approver, String role, String status, String comment) {
        ContractApprovalNode n = new ContractApprovalNode();
        n.setContractId(cid); n.setStepOrder(step); n.setNodeName(name); n.setApproverName(approver);
        n.setApproverRole(role); n.setStatus(status); n.setComment(comment);
        if (!"PENDING".equals(status)) n.setHandledAt(LocalDateTime.now().minusDays(2));
        approvalRepo.save(n);
    }

    private void savePlan(SalesContract c, String stage, BigDecimal planned, BigDecimal received, LocalDate due, String status, String remark) {
        ReceivablePlan p = new ReceivablePlan();
        p.setContractId(c.getId()); p.setContractCode(c.getContractCode()); p.setCustomerName(c.getCustomerName());
        p.setDeptName(c.getDeptName()); p.setRegionName(c.getRegionName()); p.setStageName(stage);
        p.setPlannedAmount(planned); p.setReceivedAmount(received); p.setDueDate(due);
        p.setStatus(status); p.setRemark(remark);
        planRepo.save(p);
    }

    private EquipmentArchive saveEquip(String no, String cat, String name, String model, SalesContract c,
                                       LocalDate prod, LocalDate war, String loc, String params, String parts,
                                       String history, String vendor, String extModel, String status) {
        EquipmentArchive e = new EquipmentArchive();
        e.setEquipmentNo(no); e.setEquipmentCategory(cat); e.setEquipmentName(name); e.setModelCode(model);
        e.setContractId(c.getId()); e.setContractCode(c.getContractCode()); e.setCustomerName(c.getCustomerName());
        e.setProductionDate(prod); e.setWarrantyUntil(war); e.setInstallLocation(loc); e.setOperatingParams(params);
        e.setPartsUsed(parts); e.setFaultHistorySummary(history); e.setExternalVendor(vendor); e.setExternalModel(extModel);
        e.setStatus(status);
        return equipmentRepo.save(e);
    }

    private void saveMaintPlan(String scope, String key, String name, int cycle, LocalDate nextDue, String content, String parts) {
        MaintenancePlan m = new MaintenancePlan();
        m.setPlanScope(scope); m.setTargetKey(key); m.setTargetName(name); m.setCycleDays(cycle);
        m.setNextDueDate(nextDue); m.setMaintenanceContent(content); m.setSparePartsList(parts);
        maintenanceRepo.save(m);
    }

    private void saveExp(String title, String cat, String model, String sym, String root, String sol, String parts, String author) {
        ServiceExperience e = new ServiceExperience();
        e.setTitle(title); e.setEquipmentCategory(cat); e.setEquipmentModel(model); e.setFaultSymptom(sym);
        e.setRootCause(root); e.setSolution(sol); e.setRecommendedParts(parts); e.setAuthorName(author);
        expRepo.save(e);
    }

    private IotDeviceConfig saveIotCfg(String space, String cust, String eqNo, String eqName, String meterId,
                                       String type, String unit, String ptCode, String ptName, String mode,
                                       String formula, Double min, Double max, String group, Double latest, String status) {
        IotDeviceConfig c = new IotDeviceConfig();
        c.setSpacePath(space); c.setCustomerName(cust); c.setEquipmentNo(eqNo); c.setEquipmentName(eqName);
        c.setMeterId(meterId); c.setMeterType(type); c.setMeterUnit(unit); c.setPointCode(ptCode);
        c.setPointName(ptName); c.setPointMode(mode); c.setFormulaExpr(formula); c.setAlarmMin(min);
        c.setAlarmMax(max); c.setAnalysisGroup(group); c.setLatestValue(latest); c.setStatus(status);
        return iotConfigRepo.save(c);
    }

    private void saveTelemetry(IotDeviceConfig c, double val, boolean alarm, String msg, LocalDateTime ts) {
        IotTelemetry t = new IotTelemetry();
        t.setDeviceConfigId(c.getId()); t.setEquipmentNo(c.getEquipmentNo()); t.setMeterId(c.getMeterId());
        t.setMetricType(c.getMeterType()); t.setMetricValue(val); t.setUnit(c.getMeterUnit());
        t.setIsAlarm(alarm); t.setAlarmMsg(msg); t.setRecordedAt(ts);
        telemetryRepo.save(t);
    }

    private void saveNotice(String title, String cat, String summary, String content, String att, String dept, String pub) {
        CompanyNotice n = new CompanyNotice();
        n.setTitle(title); n.setCategory(cat); n.setSummary(summary); n.setContent(content);
        n.setAttachmentName(att); n.setPublishDept(dept); n.setPublisherName(pub); n.setViewCount(18);
        noticeRepo.save(n);
    }

    private void saveWhereabouts(SysUser u, LocalDate d, String pLoc, String task, String aLoc, String status, String remark) {
        EmployeeWhereabouts w = new EmployeeWhereabouts();
        w.setUserId(u.getId()); w.setUserName(u.getRealName()); w.setRegionName(u.getRegionName());
        w.setPlanDate(d); w.setPlannedLocation(pLoc); w.setPlannedTask(task);
        w.setActualLocation(aLoc); w.setActualStatus(status); w.setRemark(remark);
        whereaboutsRepo.save(w);
    }
}
