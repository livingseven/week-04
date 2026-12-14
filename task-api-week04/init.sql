-- ============================================================
-- Week-04 建表脚本（MySQL 8）
-- 用法：mysql -u root -p < init.sql  或  mysql -u root -p taskdb < init.sql
-- 验收点：清空数据库后重新执行本文件即可完整重建（从空数据库启动）
-- 三张表关系：project 1 ──< N task 1 ──< N comment
-- ============================================================

CREATE DATABASE IF NOT EXISTS taskdb DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE taskdb;

-- 先删子表再删父表，避免外键约束报错（顺序：评论 -> 任务 -> 项目）
DROP TABLE IF EXISTS comments;
DROP TABLE IF EXISTS task;
DROP TABLE IF EXISTS project;

-- 项目表（父表）
CREATE TABLE project (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '项目 id',
    name        VARCHAR(100) NOT NULL COMMENT '项目名称',
    description VARCHAR(500) DEFAULT NULL COMMENT '项目描述',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_project_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- 任务表（中间表：既属于项目，又是评论的父表）
CREATE TABLE task (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '任务 id',
    project_id  BIGINT       NOT NULL COMMENT '所属项目 id',
    title       VARCHAR(200) NOT NULL COMMENT '任务标题',
    description VARCHAR(500) DEFAULT NULL COMMENT '任务描述',
    completed   TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否完成：0 否 1 是',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_task_project_id (project_id),
    KEY idx_task_completed (completed),
    CONSTRAINT fk_task_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='任务表';

-- 评论表（子表：评论挂在任务下，通过任务间接关联项目）
-- 表名用 comments 而不是 comment，避免与 MySQL 关键字 COMMENT 冲突
CREATE TABLE comments (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论 id',
    task_id     BIGINT       NOT NULL COMMENT '所属任务 id',
    author      VARCHAR(50)  NOT NULL COMMENT '评论人',
    content     VARCHAR(1000) NOT NULL COMMENT '评论内容',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    -- 索引：按任务查评论（列表、关联查询常用）
    KEY idx_comment_task_id (task_id),
    -- 外键：评论必须属于一个任务；删任务时级联删评论
    CONSTRAINT fk_comment_task FOREIGN KEY (task_id) REFERENCES task (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ============================================================
-- ER 关系（文字版，详细图见 ER.md）：
--   project (1) ──────< (N) task ──────< (N) comments
--   project.id = task.project_id ; task.id = comments.task_id
--   级联删除：删项目 -> 删其任务 -> 删任务下的评论
-- ============================================================
