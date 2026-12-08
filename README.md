# 重庆水泵厂营销及服务一体化管理系统（PumpMarketingServiceSystem）

《Java 应用开发框架》课程设计项目（2026-2027 学年第一学期）。
项目严格依据《营销及服务一体化管理系统技术附件》实现 **4.1–4.8 全量核心业务模块** 与 **AI 大模型智能中枢**。

## 技术栈
- **后端**：Spring Boot 3.5.7 + Spring Data JPA + Spring AOP + Bean Validation + Java 17
- **数据库**：MySQL 8/9（测试环境支持 H2 内存数据库一键跑单测）
- **前端**：Vue 3 + Axios + 原生 SVG 实时曲线图表（前后端分离，零 JSP，完全本地化依赖可离线演示）
- **AI 智能引擎**：OpenAI 兼容协议云端大模型接入（支持 DeepSeek / 通义千问 / 智谱 GLM），内置领域智能推理引擎自动降级兜底

## 一键启动与验证
```bash
# 1. 启动隔离 MySQL(3308) + Spring Boot 后端(8090) + Vue 3 前端(8091)
bash scripts/start-local.sh

# 2. 运行 JUnit 5 单元与接口集成测试
mvn test

# 3. 运行在线全链路端到端验证脚本
python3 scripts/integration_test.py

# 4. 停止全部服务
bash scripts/stop-local.sh
```

## 演示账号（密码均为 `123456`）
| 账号 | 姓名 | 角色 | 所属部门 / 片区 |
| :--- | :--- | :--- | :--- |
| `admin` | 殷佳斌 | 市场部总监 / 系统管理员 | 市场部 / 西南片区 |
| `manager` | 张明远 | 片区负责人 | 销售处 / 西南片区 |
| `sales` | 刘思涵 | 高级营销经理 | 销售处 / 西南片区 |
| `service` | 赵铁柱 | 高级售后工程师 | 售后服务部 / 西南片区 |
