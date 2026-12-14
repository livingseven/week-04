-- H2 内存库建表脚本（仅供 mvn test 使用，语法兼容 MySQL 模式）
-- 与 init.sql 三表结构保持一致：project 1:N task 1:N comments + 索引 + 外键级联

DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS project;

CREATE TABLE project (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE task (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    project_id  BIGINT       NOT NULL,
    title       VARCHAR(200) NOT NULL,
    description VARCHAR(500),
    completed   BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE
);

CREATE TABLE comments (
    id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
    task_id     BIGINT       NOT NULL,
    author      VARCHAR(50)  NOT NULL,
    content     VARCHAR(1000) NOT NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_comment_task FOREIGN KEY (task_id) REFERENCES task (id) ON DELETE CASCADE
);

CREATE INDEX idx_project_name ON project(name);
CREATE INDEX idx_task_project_id ON task(project_id);
CREATE INDEX idx_task_completed ON task(completed);
CREATE INDEX idx_comment_task_id ON comments(task_id);
