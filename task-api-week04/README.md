# Task API — Week 04 综合项目（测试版）

把前三周的知识组合成一个完整的任务管理 API：**项目 / 任务 / 评论** 三个模块，
支持关联查询、状态修改和事务，可从空数据库启动并演示核心流程。

## 1. 技术栈
- Java 17 + Spring Boot 3.4.13
- MyBatis-Plus 3.5.7（BaseMapper CRUD + 分页插件 + `@Select` 关联查询）
- MySQL 8 / H2（测试用内存库）
- springdoc 2.8.15（Swagger UI）
- JUnit 5 + MockMvc（共 31 个测试）

## 2. 三模块与表关系
```
project (项目) 1 ──< N task (任务) 1 ──< N comments (评论)
```
- `project.id = task.project_id`
- `task.id = comments.task_id`
- 外键级联：删项目 → 删其任务 → 删任务下的评论

## 3. 在 Linux 电脑上从空数据库启动（每周必做）

### 3.1 建库建表
```bash
mysql -u root -p < init.sql
mysql -u root -p -e "USE taskdb; SHOW TABLES;"   # 应看到 project / task / comments
```

### 3.2 跑测试（不需要 MySQL，用 H2 内存库）
```bash
bash verify.sh
# 期望：Tests run: 31, Failures: 0, Errors: 0  +  BUILD SUCCESS
```

### 3.3 启动程序
```bash
java -jar target/task-api-0.4.0-SNAPSHOT.jar
# 看到 Started TaskApiApplication 与 Tomcat started on port 8080
```
打开接口文档：`http://localhost:8080/swagger-ui.html`

> 数据库账号密码与端口可用环境变量覆盖：`DB_URL` / `DB_USER` / `DB_PASSWORD`。

## 4. 核心接口一览

| 模块 | 方法 | 路径 | 说明 |
|---|---|---|---|
| 项目 | POST | `/api/projects` | 新增项目 |
| 项目 | GET | `/api/projects/{id}/overview` | 关联统计：项目+任务数+评论数 |
| 项目 | POST | `/api/projects/with-full-chain` | **事务**：一次建项目+任务+评论 |
| 任务 | GET | `/api/tasks/page` | 分页 + 条件查询 |
| 任务 | GET | `/api/tasks/{id}/detail` | **关联详情**：任务+项目名+评论列表 |
| 任务 | PATCH | `/api/tasks/{id}/status?completed=true` | **状态修改** |
| 评论 | POST | `/api/comments` | 新增评论 |
| 评论 | GET | `/api/comments/vo?taskId=1` | **关联查询**：评论+任务标题+项目名 |

完整请求示例见 `api-test.http`（IDEA Ultimate 可直接点运行，或用 Swagger 的 Try it out）。

## 5. 从空数据库演示核心流程（周末验收）

1. 清空数据库后执行 `init.sql`，`SHOW TABLES` 只有三张空表。
2. Swagger 调用 `POST /api/projects/with-full-chain`，一次返回项目/任务/评论三个 id。
3. 调用 `GET /api/comments/vo`，看到评论里带出了任务标题和项目名。
4. 调用 `PATCH /api/tasks/1/status?completed=true`，再查该任务状态变为已完成。
5. `bash verify.sh`，31 个测试全绿。
6. Git 打标签 `week-04`（步骤见 `TEAM_PR.md`）。

## 6. 学习记录与审查记录
- `LEARNING.md` — 本周知识点与问题记录
- `SKILL_REVIEW.md` — 任务3：用 Skill 辅助审查 SQL/测试的记录（含人工核对结论）
- `ER.md` — 三表 ER 图
- `SCAFFOLD.md` / `TEAM_PR.md` — 脚手架与团队 Git 流程
