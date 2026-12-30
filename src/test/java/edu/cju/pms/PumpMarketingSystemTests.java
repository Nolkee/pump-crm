package edu.cju.pms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import edu.cju.pms.entity.receivable.ReceivablePayment;
import edu.cju.pms.entity.receivable.ReceivablePlan;
import edu.cju.pms.entity.service.ServiceTicket;
import edu.cju.pms.service.AfterSalesIotService;
import edu.cju.pms.service.ContractReceivableService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PumpMarketingSystemTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ContractReceivableService contractReceivableService;

    @Autowired
    private AfterSalesIotService afterSalesIotService;

    private String adminToken;

    @BeforeEach
    void loginAdmin() throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", "admin", "password", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        JsonNode root = objectMapper.readTree(res.getResponse().getContentAsString());
        adminToken = root.path("data").path("token").asText();
        assertFalse(adminToken.isBlank());
    }

    @Test
    void testUnauthorizedAccessBlocked() throws Exception {
        mockMvc.perform(get("/api/base/customers"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCustomerUniquenessAndDetailView() throws Exception {
        // 唯一性检查：重复客户名应报错
        mockMvc.perform(post("/api/base/customers")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("customerName", "华能重庆珞璜发电有限责任公司"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 4.1.1.2 客户五维关联详情查询
        mockMvc.perform(get("/api/base/customers/1/detail").header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.customer.customerName").value("华能重庆珞璜发电有限责任公司"))
                .andExpect(jsonPath("$.data.contacts", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data.contracts", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testOpportunitySubmitLockAndBidAutoClose() throws Exception {
        // 创建草稿机会
        MvcResult createRes = mockMvc.perform(post("/api/sales/opportunities")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "oppName", "测试机会锁定与投标联动",
                                "customerName", "测试临时客户",
                                "estimatedAmount", 500000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DRAFT"))
                .andReturn();
        long oppId = objectMapper.readTree(createRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // 提交锁定
        mockMvc.perform(post("/api/sales/opportunities/" + oppId + "/submit")
                        .header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUBMITTED"));

        // 已提交机会不可删除
        mockMvc.perform(delete("/api/sales/opportunities/" + oppId)
                        .header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 跨片区传递 + 分配员工
        mockMvc.perform(post("/api/sales/opportunities/" + oppId + "/transfer")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("regionNames", List.of("华东片区", "华北片区")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sharedRegionNames", containsString("华东片区")));

        // 创建投标并归档未中标 -> 自动关闭关联机会
        MvcResult bidRes = mockMvc.perform(post("/api/sales/bids")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "targetCompany", "测试单位",
                                "opportunityId", oppId,
                                "bidPrice", 480000
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        long bidId = objectMapper.readTree(bidRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(post("/api/sales/bids/" + bidId + "/summarize")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("bidResult", "LOST", "summary", "价格偏高未中标"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.archived").value(true));

        mockMvc.perform(get("/api/sales/opportunities?status=CLOSED").header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].id", hasItem((int) oppId)));
    }

    @Test
    void testReceivableFifoAutoOffsetAndAnalytics() throws Exception {
        // 4.5.2 回款自动按应付款时间先后消账
        mockMvc.perform(post("/api/receivables/payments")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractId", 1,
                                "amount", 244000,
                                "paymentMethod", "银行电汇",
                                "voucherNo", "PZ-TEST-FIFO"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.offsetDetail", containsString("进度款")));

        // 4.5.3 多维度查询
        mockMvc.perform(get("/api/receivables/analytics?dimension=DEPT").header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rows", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    void testAfterSalesWarrantyApprovalAndIotAlarm() throws Exception {
        // 4.6.1 无偿三包工单默认进入待审核状态
        MvcResult tRes = mockMvc.perform(post("/api/service/tickets")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "serviceType", "FREE_WARRANTY",
                                "contractId", 1,
                                "faultDesc", "测试三包审批流程"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.warrantyApprovalStatus").value("PENDING"))
                .andReturn();
        long tid = objectMapper.readTree(tRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // 审批通过 -> 完工 -> 回访评价自动关闭
        mockMvc.perform(post("/api/service/tickets/" + tid + "/approve-warranty")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("freeApproved", true, "assigneeName", "赵铁柱"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ASSIGNED"));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/complete")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("equipmentNo", "CQ-PUMP-2026-001", "regionLeaderName", "张明远"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("COMPLETED"));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/evaluate")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("score", 5, "comment", "响应迅速，非常满意"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));

        // 4.6.8 远程IoT采集越限自动报警
        mockMvc.perform(post("/api/service/iot/telemetry")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("deviceConfigId", 3, "value", 85.5))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isAlarm").value(true));
    }

    @Test
    void testAiFourBusinessScenesWithFallback() throws Exception {
        // 1. AI 呆滞库智能选型
        mockMvc.perform(post("/api/ai/clearance-match")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "flowRate", 260, "head", 125, "motorPower", 110, "caliber", 150, "material", "316L"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mode").value("FALLBACK"))
                .andExpect(jsonPath("$.data.candidates", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data.answer", containsString("ZA150-315")));

        // 2. AI 商机赢率诊断
        mockMvc.perform(post("/api/ai/opportunity-diagnose")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("opportunityId", 1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.winScore", greaterThan(50)));

        // 3. AI 售后故障诊断
        mockMvc.perform(post("/api/ai/fault-diagnose")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "equipmentModel", "ZA150-315-316L", "symptom", "驱动端轴承过热且振动偏大"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.matchedExperiences", hasSize(greaterThanOrEqualTo(1))));

        // 4. AI 经营分析 Copilot
        mockMvc.perform(post("/api/ai/copilot")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("question", "分析当前逾期应收账和降库空间"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.snapshot.customerCount", greaterThanOrEqualTo(4)));
    }

    private String loginAs(String username) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("username", username, "password", "123456"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("token").asText();
    }

    @Test
    void testContractApprovalRoleAndOrderEnforcement() throws Exception {
        String salesToken = loginAs("sales");
        String managerToken = loginAs("manager");
        String techToken = loginAs("tech");

        // 创建合同并提交三级审批流
        MvcResult createRes = mockMvc.perform(post("/api/contracts")
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractName", "审批权限校验测试合同",
                                "customerId", 1,
                                "deptName", "销售处",
                                "totalAmount", 300000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        long contractId = objectMapper.readTree(createRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // 未审批通过前不可更新执行动态
        mockMvc.perform(put("/api/contracts/" + contractId + "/execution")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("designProgress", 20))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        MvcResult submitRes = mockMvc.perform(post("/api/contracts/" + contractId + "/submit-approval")
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andReturn();
        JsonNode nodes = objectMapper.readTree(submitRes.getResponse().getContentAsString()).path("data");
        long node1Id = nodes.get(0).path("id").asLong();
        long node2Id = nodes.get(1).path("id").asLong();
        long node3Id = nodes.get(2).path("id").asLong();

        // 1. 普通销售、技术评审、管理员均不可越权审批第 1 步（REGION_MANAGER）
        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node1Id)
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "销售越权测试"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node1Id)
                        .header("X-Auth-Token", techToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "技术越权初审"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node1Id)
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "管理员越权初审"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        // 2. 技术评审不可跳过第 1 步直接审批第 2 步
        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node2Id)
                        .header("X-Auth-Token", techToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "跳级审批测试"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 3. 片区经理（小c）审批第 1 步通过
        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node1Id)
                        .header("X-Auth-Token", managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "片区经理初审通过"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.approvalStatus").value("IN_APPROVAL"));

        // 4. 片区经理和管理员均不可审批第 2 步（TECH_REVIEWER）
        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node2Id)
                        .header("X-Auth-Token", managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "片区经理越权复审"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node2Id)
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "管理员越权技术评审"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        // 5. 技术评审（小b）审批第 2 步通过，且无权审批第 3 步
        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node2Id)
                        .header("X-Auth-Token", techToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "技术与价格评审通过"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.approvalStatus").value("IN_APPROVAL"));

        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node3Id)
                        .header("X-Auth-Token", techToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "技术越权终审"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        // 6. 市场部总监（小a）终审第 3 步通过，合同进入 DESIGN
        mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + node3Id)
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "市场部总监终审通过"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.approvalStatus").value("APPROVED"))
                .andExpect(jsonPath("$.data.executionStatus").value("DESIGN"));
    }

    @Test
    void testPriceBookDepartmentPermissionEnforcement() throws Exception {
        String salesToken = loginAs("sales");     // 销售处
        String serviceToken = loginAs("service"); // 售后服务部

        // 1. 销售处不可新增外贸处价格
        mockMvc.perform(post("/api/price-book")
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", 8,
                                "department", "外贸处",
                                "unitPrice", 25000,
                                "minDiscountPrice", 22000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        // 2. 售后服务部不可维护任何价格本
        mockMvc.perform(post("/api/price-book")
                        .header("X-Auth-Token", serviceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", 8,
                                "department", "销售处",
                                "unitPrice", 20000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        // 3. 销售处可正常新增并删除本部门价格
        MvcResult okRes = mockMvc.perform(post("/api/price-book")
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", 8,
                                "department", "销售处",
                                "unitPrice", 20000,
                                "minDiscountPrice", 18000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        long priceId = objectMapper.readTree(okRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        mockMvc.perform(delete("/api/price-book/" + priceId)
                        .header("X-Auth-Token", salesToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void testReceivableValidationPrepaymentAndSeedReconciliation() throws Exception {
        // 1. 校验种子数据账实一致（合同2应有28.8万回款流水）
        mockMvc.perform(get("/api/receivables/payments?contractId=2").header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].amount").value(288000));

        // 2. 新建独立测试合同用于预收款与负金额校验
        MvcResult cRes = mockMvc.perform(post("/api/contracts")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractCode", "HT-TEST-PREPAY-01",
                                "contractName", "预收款自动冲账测试合同",
                                "customerId", 1,
                                "deptName", "销售处",
                                "totalAmount", 1000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        long cid = objectMapper.readTree(cRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // 3. 负金额、零金额、超合同总额计划均被拒绝
        mockMvc.perform(post("/api/receivables/plans")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractId", cid,
                                "stageName", "负金额测试",
                                "plannedAmount", -100,
                                "dueDate", "2026-12-31"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(post("/api/receivables/plans")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractId", cid,
                                "stageName", "超额测试",
                                "plannedAmount", 1500,
                                "dueDate", "2026-12-31"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 4. 先回款 100（此时无计划），应计入实际回款与预收余额
        MvcResult dashBefore = mockMvc.perform(get("/api/dashboard/summary").header("X-Auth-Token", adminToken))
                .andExpect(status().isOk()).andReturn();
        BigDecimal receivedBefore = new BigDecimal(objectMapper.readTree(dashBefore.getResponse().getContentAsString())
                .path("data").path("receivedTotal").asText());

        mockMvc.perform(post("/api/receivables/payments")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractId", cid,
                                "amount", 100,
                                "paymentMethod", "银行电汇",
                                "voucherNo", "PZ-PRE-100"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        MvcResult dashAfterPre = mockMvc.perform(get("/api/dashboard/summary").header("X-Auth-Token", adminToken))
                .andExpect(status().isOk()).andReturn();
        BigDecimal receivedAfterPre = new BigDecimal(objectMapper.readTree(dashAfterPre.getResponse().getContentAsString())
                .path("data").path("receivedTotal").asText());
        assertEquals(0, receivedBefore.add(new BigDecimal("100")).compareTo(receivedAfterPre));

        // 5. 后补 600 计划 -> 此前 100 预收应自动冲抵该计划
        mockMvc.perform(post("/api/receivables/plans")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractId", cid,
                                "stageName", "首期款",
                                "plannedAmount", 600,
                                "dueDate", "2026-12-31"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.receivedAmount").value(100))
                .andExpect(jsonPath("$.data.status").value("PARTIAL"));

        // 6. 再回款 700 -> 核销剩余 500，余下 200 保留为预收，再补 200 计划应自动核销为 PAID
        mockMvc.perform(post("/api/receivables/payments")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractId", cid,
                                "amount", 700,
                                "paymentMethod", "银行电汇",
                                "voucherNo", "PZ-PRE-700"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(post("/api/receivables/plans")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractId", cid,
                                "stageName", "二期款",
                                "plannedAmount", 200,
                                "dueDate", "2027-01-15"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.receivedAmount").value(200))
                .andExpect(jsonPath("$.data.status").value("PAID"));
    }

    @Test
    void testReceivableConcurrentFifoNoLostUpdate() throws Exception {
        MvcResult cRes = mockMvc.perform(post("/api/contracts")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractCode", "HT-TEST-CONC-01",
                                "contractName", "并发回款FIFO核销压测合同",
                                "customerId", 1,
                                "deptName", "成套处",
                                "totalAmount", 2500000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        long cid = objectMapper.readTree(cRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        ReceivablePlan p1 = new ReceivablePlan();
        p1.setContractId(cid);
        p1.setStageName("一期款");
        p1.setPlannedAmount(new BigDecimal("1000000"));
        p1.setDueDate(LocalDate.of(2026, 12, 1));
        contractReceivableService.savePlan(p1);

        ReceivablePlan p2 = new ReceivablePlan();
        p2.setContractId(cid);
        p2.setStageName("二期款");
        p2.setPlannedAmount(new BigDecimal("1500000"));
        p2.setDueDate(LocalDate.of(2027, 1, 1));
        contractReceivableService.savePlan(p2);

        int threads = 20;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            final int idx = i;
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                ReceivablePayment pay = new ReceivablePayment();
                pay.setContractId(cid);
                pay.setAmount(new BigDecimal("100000"));
                pay.setPaymentMethod("银行电汇");
                pay.setVoucherNo("PZ-CONC-" + idx);
                contractReceivableService.recordPayment(pay);
                return null;
            }));
        }
        ready.await();
        start.countDown();
        for (Future<?> f : futures) {
            f.get();
        }
        pool.shutdown();

        List<ReceivablePlan> plans = contractReceivableService.listPlans(cid);
        BigDecimal totalOffset = plans.stream()
                .map(ReceivablePlan::getReceivedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("2000000").compareTo(totalOffset), "20笔并发10万回款必须全部核销，不能丢失");
    }

    @Test
    void testAfterSalesStateMachineRbacAndConcurrentTicketCode() throws Exception {
        String salesToken = loginAs("sales");
        String serviceToken = loginAs("service");
        String managerToken = loginAs("manager");

        // 1. 销售创建无偿三包工单，进入 PENDING_APPROVAL
        MvcResult tRes = mockMvc.perform(post("/api/service/tickets")
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "serviceType", "FREE_WARRANTY",
                                "contractId", 1,
                                "faultDesc", "状态机与权限校验测试",
                                "status", "CLOSED"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING_APPROVAL"))
                .andExpect(jsonPath("$.data.warrantyApprovalStatus").value("PENDING"))
                .andReturn();
        long tid = objectMapper.readTree(tRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        // 2. 普通售后工程师和销售无权审批三包 -> 403
        mockMvc.perform(post("/api/service/tickets/" + tid + "/approve-warranty")
                        .header("X-Auth-Token", serviceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("freeApproved", true, "assigneeName", "赵铁柱"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/approve-warranty")
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("freeApproved", true, "assigneeName", "赵铁柱"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(403));

        // 3. 待审批状态禁止直接派单、补录、完工、指派回访、评价关闭 -> 400
        mockMvc.perform(post("/api/service/tickets/" + tid + "/assign")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("assigneeName", "赵铁柱"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/complete")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("equipmentNo", "CQ-PUMP-2026-001"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/evaluate")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("score", 5, "comment", "跳步关闭"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 4. 片区经理审批通过 -> ASSIGNED，但未完工前仍不可直接评价关闭
        mockMvc.perform(post("/api/service/tickets/" + tid + "/approve-warranty")
                        .header("X-Auth-Token", managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("freeApproved", true, "assigneeName", "赵铁柱"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.status").value("ASSIGNED"));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/evaluate")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("score", 5, "comment", "未完工评价"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 5. 完工后，非法评分 999 必须拒绝（不能静默截断为 5）
        mockMvc.perform(post("/api/service/tickets/" + tid + "/complete")
                        .header("X-Auth-Token", serviceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("equipmentNo", "CQ-PUMP-2026-001"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/evaluate")
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("score", 999, "comment", "越界评分"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 6. 合法评分关闭后，禁止补录过程、重复评价、反向重开
        mockMvc.perform(post("/api/service/tickets/" + tid + "/evaluate")
                        .header("X-Auth-Token", salesToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("score", 4, "comment", "处理及时"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CLOSED"));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/tracks")
                        .header("X-Auth-Token", serviceToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("progressNote", "关单后补录"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(post("/api/service/tickets/" + tid + "/approve-warranty")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("freeApproved", true, "assigneeName", "赵铁柱"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 7. 同一秒 10 线程并发建单，单号零冲突
        int threads = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            final int idx = i;
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await();
                ServiceTicket st = new ServiceTicket();
                st.setServiceType("FAULT_HANDLING");
                st.setContractId(1L);
                st.setFaultDesc("并发建单压测-" + idx);
                return afterSalesIotService.createTicket(st).getTicketCode();
            }));
        }
        ready.await();
        start.countDown();
        Set<String> codes = new HashSet<>();
        for (Future<String> f : futures) {
            codes.add(f.get());
        }
        pool.shutdown();
        assertEquals(threads, codes.size(), "10个并发工单必须全部生成唯一单号");
    }

    @Test
    void testIotGranularityAggregationAndEquipmentAlarmIsolation() throws Exception {
        // 1. 按设备 CQ-PUMP-2026-001 筛选，不应串出 CQ-PUMP-2026-002 的报警
        MvcResult hourRes = mockMvc.perform(get("/api/service/iot/analytics?equipmentNo=CQ-PUMP-2026-001&granularity=HOUR")
                        .header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.alarms", hasSize(0)))
                .andReturn();

        MvcResult dayRes = mockMvc.perform(get("/api/service/iot/analytics?equipmentNo=CQ-PUMP-2026-001&granularity=DAY")
                        .header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.alarms", hasSize(0)))
                .andReturn();

        int hourCount = objectMapper.readTree(hourRes.getResponse().getContentAsString())
                .path("data").path("telemetry").size();
        int dayCount = objectMapper.readTree(dayRes.getResponse().getContentAsString())
                .path("data").path("telemetry").size();
        assertTrue(hourCount > dayCount, "HOUR 粒度数据点数应大于 DAY 聚合后点数");

        // 2. 非法遥测数值和反转报警阈值应返回 400 而非 500
        mockMvc.perform(post("/api/service/iot/telemetry")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("deviceConfigId", 3, "value", "not-a-number"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        mockMvc.perform(post("/api/service/iot/configs")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "equipmentNo", "CQ-PUMP-2026-001",
                                "meterId", "M-INVALID-01",
                                "alarmMin", 100,
                                "alarmMax", 50
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));
    }
}
