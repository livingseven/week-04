package com.example.taskapi.vo;

// 事务接口返回：一次创建 项目 + 任务 + 评论 后，三者的 id 与关键字段
// 用来证明「三步都在一个事务里成功」，Swagger 一眼能看到
public class ChainResultVO {

    private Long projectId;
    private String projectName;
    private Long taskId;
    private String taskTitle;
    private Long commentId;
    private String commentContent;

    public ChainResultVO() {
    }

    public ChainResultVO(Long projectId, String projectName, Long taskId,
                         String taskTitle, Long commentId, String commentContent) {
        this.projectId = projectId;
        this.projectName = projectName;
        this.taskId = taskId;
        this.taskTitle = taskTitle;
        this.commentId = commentId;
        this.commentContent = commentContent;
    }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }
    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public Long getTaskId() { return taskId; }
    public void setTaskId(Long taskId) { this.taskId = taskId; }
    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
    public Long getCommentId() { return commentId; }
    public void setCommentId(Long commentId) { this.commentId = commentId; }
    public String getCommentContent() { return commentContent; }
    public void setCommentContent(String commentContent) { this.commentContent = commentContent; }
}
