# 临床数据仓库

基础病情只在这里追加。挂号、食材推荐和报告解读只发命令或读当前快照。

架构规范在同级仓库 `moonligh-platform` 的 `docs/企业架构规范.md`。

内部分四层：`controller`、`service`、`domain`、`infrastructure.persistence`。领域不依赖 Web 和 MyBatis。事务在 `ClinicalRecordService`。SQL 在 `src/main/resources/mapper/ClinicalChartMapper.xml`。

- 运行时服务名 `clinical-record`，端口 18090
- `POST /internal/facts`（`FactController`）
- `GET /internal/patients/{patientId}/snapshot`（`SnapshotController`）
- 响应是平台 `Result`。成功时 `code` 为 200，`data` 是快照
- 内部令牌走平台过滤器，请求头 `X-Internal-Token`，配置 `consult.auth.internal-token`

JDK 21，Spring Boot 4.1.1。测试使用 H2：`mvn -B test`。
