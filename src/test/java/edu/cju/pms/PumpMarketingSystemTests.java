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

import java.util.List;
import java.util.Map;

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
    void testAuthMeAndAiTestConnection() throws Exception {
        mockMvc.perform(get("/api/auth/me").header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.realName").value("殷佳斌"));

        mockMvc.perform(post("/api/ai/test-connection")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mode").value("FALLBACK"));
    }

    @Test
    void testBatchStaffTransferContractApprovalAndPriceUniqueness() throws Exception {
        // 4.1.2 批量调动营销人员
        mockMvc.perform(post("/api/base/staff/transfer")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "userIds", List.of(3),
                                "targetRegionId", 2,
                                "reason", "单元测试调动"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].toRegionName").value("华东片区"));

        // 4.3 合同创建 + 提交三级审批 + 逐级通过
        MvcResult cRes = mockMvc.perform(post("/api/contracts")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "contractName", "单测三级审批合同",
                                "customerId", 1,
                                "deptName", "销售处",
                                "totalAmount", 300000
                        ))))
                .andExpect(status().isOk())
                .andReturn();
        long contractId = objectMapper.readTree(cRes.getResponse().getContentAsString()).path("data").path("id").asLong();

        MvcResult nodesRes = mockMvc.perform(post("/api/contracts/" + contractId + "/submit-approval")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("[]"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andReturn();
        JsonNode nodes = objectMapper.readTree(nodesRes.getResponse().getContentAsString()).path("data");
        for (int i = 0; i < nodes.size(); i++) {
            long nodeId = nodes.get(i).path("id").asLong();
            mockMvc.perform(post("/api/contracts/" + contractId + "/approve/" + nodeId)
                            .header("X-Auth-Token", adminToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of("approved", true, "comment", "同意"))))
                    .andExpect(status().isOk());
        }

        // 4.4 同部门同产品重复价格拦截
        mockMvc.perform(post("/api/price-book")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "productId", 1, "department", "销售处", "unitPrice", 680000
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(400));

        // 4.7 公告浏览计数 + 4.8 周报领导批阅
        mockMvc.perform(get("/api/office/notices/1").header("X-Auth-Token", adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.viewCount", greaterThanOrEqualTo(19)));

        mockMvc.perform(post("/api/office/weekly-reports/2/review")
                        .header("X-Auth-Token", adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("leaderComment", "已阅，干得漂亮"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REVIEWED"));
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
}
