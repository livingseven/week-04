package com.example.taskapi.vo;

import java.util.List;

// 任务详情关联视图：任务本身 + 所属项目名 + 该任务下的评论列表
// 由 TaskService 组装（跨三张表：task -> project -> comments）
public class TaskDetailVO {

    private Long id;
    private String title;
    private String description;
    private Boolean completed;
    private Long projectId;
    private String projectName;
    private List<CommentVO> comments;

    public TaskDetailVO() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Boolean getCompleted() { return completed; }
    public void setCompleted(Boolean completed) { this.completed = completed; }
    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public List<CommentVO> getComments() { return comments; }
    public void setComments(List<CommentVO> comments) { this.comments = comments; }
}
