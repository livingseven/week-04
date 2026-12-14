package com.example.taskapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// 事务接口专用请求体：一次创建 项目 + 任务 + 评论
public class FullChainRequest {

    @NotBlank(message = "项目名称不能为空")
    @Size(max = 100, message = "项目名称最长 100 字")
    private String projectName;

    @Size(max = 500, message = "项目描述最长 500 字")
    private String projectDescription;

    @NotBlank(message = "任务标题不能为空")
    @Size(max = 200, message = "任务标题最长 200 字")
    private String taskTitle;

    @NotBlank(message = "评论人不能为空")
    @Size(max = 50, message = "评论人最长 50 字")
    private String commentAuthor;

    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容最长 1000 字")
    private String commentContent;

    public String getProjectName() { return projectName; }
    public void setProjectName(String projectName) { this.projectName = projectName; }
    public String getProjectDescription() { return projectDescription; }
    public void setProjectDescription(String projectDescription) { this.projectDescription = projectDescription; }
    public String getTaskTitle() { return taskTitle; }
    public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
    public String getCommentAuthor() { return commentAuthor; }
    public void setCommentAuthor(String commentAuthor) { this.commentAuthor = commentAuthor; }
    public String getCommentContent() { return commentContent; }
    public void setCommentContent(String commentContent) { this.commentContent = commentContent; }
}
