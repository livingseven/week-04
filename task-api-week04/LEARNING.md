# Week-04 学习记录

## 一、本周目标
把前三周的组合起来：一个能跑的任务管理 API 测试版，包含项目、任务、评论三个模块。

## 二、三个模块的接口范围（任务1）
- **项目**：增删改查 + 详情 + 关联统计（任务数/评论数）+ 三级联事务
- **任务**：增删改查 + 分页条件查询 + 状态修改 + 关联详情
- **评论**：增删改查 + 按任务筛选 + 关联查询（带出任务标题和项目名）

## 三、表关系怎么落地（任务1）
- 新增 `comments` 表，`task_id` 外键指向 `task`。
- 表名用 `comments` 而不是 `comment`，因为 `COMMENT` 是 MySQL 关键字，直接用会踩坑。
- 删表/清库顺序必须是 评论 → 任务 → 项目（子表先删），否则外键约束报错。
- 测试里每个用例前也按这个顺序清表，保证用例之间不串数据。

## 四、条件查询、分页、事务的复习（任务2）
- 分页靠 MyBatis-Plus 的 `PaginationInnerInterceptor`，否则是全量查完再内存截断，不是真分页。
- 条件查询用 `LambdaQueryWrapper` 的 `.eq(条件, 字段, 值)`，条件为 false 时不拼接 WHERE，实现可选筛选。
- 事务用 `@Transactional(rollbackFor = Exception.class)`，本周升级成三级联：项目+任务+评论要么全成、要么全回滚。
- 回滚测试的关键：用 `TransactionTemplate` 包住会抛异常的方法，异常后断言三张表都没有脏数据。

## 五、关联查询的两种写法（任务2）
1. **SQL JOIN**：在 `CommentMapper` 用 `@Select` 写两级 LEFT JOIN，把 task_title、project_name 查出来，
   列别名下划线转驼峰自动映射到 `CommentVO`。用 LEFT JOIN 不用 INNER JOIN，避免关联数据缺失时评论消失。
2. **Service 组装**：任务详情在 Controller 里组合 `TaskService`（任务+项目名）和 `CommentService`（评论列表）。
   这里刻意不让 TaskService 反向注入 CommentService，否则会循环依赖（CommentService 已依赖 TaskService）。

## 六、状态修改（任务2）
用 `PATCH /api/tasks/{id}/status?completed=true`，只改 `completed` 一个字段，不动其他信息。
HTTP 语义上 PATCH 表示局部更新，比 PUT 更贴切。

## 七、Skill 辅助审查（任务3）
见 `SKILL_REVIEW.md`。重点体会：工具给的建议要人工核对，不能直接照单全收——
这次它报的 6 个"路径冲突"其实是误报（同一路径不同 HTTP 方法是合法设计），核掉后没有采纳。

## 八、遇到的问题
1. 本机只有 JDK 8，Boot 3 必须 17 → 在 Linux 电脑用 JDK 17 跑。
2. 外键级联导致测试清表顺序错误 → 改成评论→任务→项目。
3. 写代码时一度想让 TaskService 注入 CommentService → 发现循环依赖，改为 Controller 层组装。
4. Skill 审查的误报 → 人工核对后驳回。
