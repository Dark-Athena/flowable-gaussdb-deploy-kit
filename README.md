# Flowable-GaussDB 部署包（M 兼容模式 + 官方驱动）

解压后先读 `实施手册.md`。本文件只给最短路径。

## 30 秒选型

| 你的情况 | 做法 |
|---|---|
| Flowable 6.8.1，库是 lctn=0，想让应用自己建表 | 场景一：放 `GaussMLiquibaseDatabase` + `resources-m` 服务文件，预建 `sql/flowable-6.8.1-m/liquibase-only/liquibase-lock.sql`，`database-schema-update: true` |
| lctn=1，或 DBA 统一建表，或已有库 | 场景二：按 `sql/flowable-6.8.1-m/ORDER.txt` 建 45 张表，`database-schema-update: "off"` |
| Flowable 8.0 | 场景三（lctn=0 自动）或场景四（手工建表 + `"off"`，0/1 通用） |
| Flowable 6.8.1 官方 UI（flowable-ui.war）连 M 库 | 场景五：`ui/adapter.jar` + 预建 `sql/ui-6.8.1-m/liquibase-meta.sql`，`ui/start-ui.sh` 或 `.bat` 启动 |

所有场景共同点：`databaseType=mysql`（Spring Boot 用 `config/FlowableGaussMConfig.java` 的 Configurer 设置），驱动 `com.huawei.gaussdb.jdbc.Driver`，URL `jdbc:gaussdb://`。

## 目录

- `实施手册.md`：环境判定、4 个场景步骤、验收、离线构建、故障排查
- `sql/verify.sql`：验收查询（表数、版本行、事件表、changelog）
- `sql/ui-verify.sql`：官方 UI 验收查询（8 引擎 changelog、admin、流程与模型记录）
- `sql/flowable-6.8.1-m/`：16 个建表脚本 + 执行顺序 + 锁表（仅场景一）
- `sql/flowable-8.0-m/`：5 个建表脚本 + 执行顺序
- `sql/ui-6.8.1-m/liquibase-meta.sql`：UI 首启前预建的 16 张 Liquibase 元数据表
- `src/`：Liquibase 扩展、验证工具、元数据探针
- `ui/`：官方 UI 适配（`adapter.jar`、源码、构建与启动脚本）
- `ui/demo/expense-approval.bpmn20.xml`：双分支演示流程（金额 ≥1000 走经理审批→财务归档，否则走备案）
- `config/`：Spring Boot 配置示例
- `resources-m/`、`resources-apg/`：`META-INF/services` 服务文件（M 库只用 m 目录）

## 已验证的组合

- 6.8.1 / lctn=0 / 自动：47 表，changelog 3 行，重启与 false 校验均通过
- 6.8.1 / lctn=0 与 lctn=1 / 预建 45 表 + `off`：首跑与重启均 SUCCESS，0 ERROR
- 8.0 / lctn=0 与 lctn=1 / 预建 45 表 + `off`：首跑与重启均 SUCCESS
- lctn=1 + 自动建表：不可用（6.8.1 首次启动失败，8.0 重启失败）
- 官方 UI 6.8.1 / M / lctn=0 / adapter + 预建 16 表：8 个引擎全部就绪，87 表，changelog 1/2/3/8/5/2/15/2，登录、发起并完成流程、建模器建模型均通过，0 ERROR
- 官方 UI 演示流程 `ui/demo/expense-approval.bpmn20.xml`：amount=1500 走 manager→archive→endHigh，amount=200 走 filing→endLow，两次运行在 `ACT_HI_ACTINST` 中互不串支
- 驱动：506.0.0.b058 与 507 安装包自带 `driver/gaussdbjdbc.jar` 在上述场景行为一致
