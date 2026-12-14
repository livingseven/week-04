# Week-04 脚手架说明

## 目录结构
```
task-api-week04/
├── pom.xml                     # Boot 3.4.13 + MP 3.5.7 + springdoc + H2
├── init.sql                    # MySQL 建表（project/task/comments）
├── verify.sh                   # 一键验证
├── api-test.http               # 接口请求集合
├── README.md / LEARNING.md / SKILL_REVIEW.md / ER.md / TEAM_PR.md
├── .github/workflows/ci.yml    # GitHub Actions：mvn clean verify
└── src/
    ├── main/
    │   ├── java/com/example/taskapi/
    │   │   ├── common/      # 统一响应、错误码、全局异常
    │   │   ├── config/      # 分页插件、OpenAPI
    │   │   ├── controller/  # Project / Task / Comment / Health
    │   │   ├── dto/         # 请求体 + 校验
    │   │   ├── entity/      # Project / Task / Comment
    │   │   ├── mapper/      # BaseMapper + @Select 关联查询
    │   │   ├── service/     # 业务逻辑 + 事务
    │   │   └── vo/          # 关联查询结果
    │   └── resources/       # application.yml / application-test.yml / init.sql
    └── test/
        ├── java/...         # 31 个测试
        └── resources/schema-test.sql  # H2 建表
```

## 关键约定
- 版本 0.4.0-SNAPSHOT，jar 名 `task-api-0.4.0-SNAPSHOT.jar`
- 端口 8080（可用环境变量或 application.yml 改）
- 测试 profile 用 H2，运行 profile 用 MySQL
- 依赖注入统一用构造器注入
