# Week-04 ER 关系图

## 文字版
```
  project (1) ──────< (N) task ──────< (N) comments
     |                    |                  |
   id (PK)             id (PK)            id (PK)
   name                project_id (FK)    task_id (FK)
   description         title              author
   created_at          description        content
   updated_at          completed          created_at
                       created_at         updated_at
                       updated_at
```

## 关系说明
- 一个项目下有多个任务：`task.project_id → project.id`
- 一个任务下有多条评论：`comments.task_id → task.id`
- 评论通过任务间接属于项目（两级关联）
- 级联删除：删项目 → 自动删任务 → 自动删评论

## 索引
| 表 | 索引 | 用途 |
|---|---|---|
| project | idx_project_name | 按名称查项目 |
| task | idx_task_project_id | 查某项目的任务、分页 |
| task | idx_task_completed | 按完成状态筛选 |
| comments | idx_comment_task_id | 查某任务的评论、关联查询 |

## Mermaid（可直接粘到支持 Mermaid 的编辑器查看）
```mermaid
erDiagram
    PROJECT ||--o{ TASK : has
    TASK ||--o{ COMMENTS : has
    PROJECT {
        bigint id PK
        varchar name
        varchar description
    }
    TASK {
        bigint id PK
        bigint project_id FK
        varchar title
        boolean completed
    }
    COMMENTS {
        bigint id PK
        bigint task_id FK
        varchar author
        varchar content
    }
```
