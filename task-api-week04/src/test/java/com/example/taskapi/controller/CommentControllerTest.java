package com.example.taskapi.controller;

import com.example.taskapi.common.ErrorCode;
import com.example.taskapi.entity.Project;
import com.example.taskapi.entity.Task;
import com.example.taskapi.mapper.CommentMapper;
import com.example.taskapi.mapper.ProjectMapper;
import com.example.taskapi.mapper.TaskMapper;
import com.example.taskapi.service.ProjectService;
import com.example.taskapi.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CommentControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ProjectMapper projectMapper;
    @Autowired TaskMapper taskMapper;
    @Autowired CommentMapper commentMapper;
    @Autowired ProjectService projectService;
    @Autowired TaskService taskService;

    private Task task;

    @BeforeEach
    void clean() {
        commentMapper.delete(null);
        taskMapper.delete(null);
        projectMapper.delete(null);
        Project p = projectService.create("评论项目", "d");
        task = taskService.create(p.getId(), "评论任务", "d");
    }

    @Test
    void createComment_success_returns201WithContent() throws Exception {
        mockMvc.perform(post("/api/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskId\":" + task.getId()
                                + ",\"author\":\"张三\",\"content\":\"很好\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.content").value("很好"));
    }

    @Test
    void createComment_taskNotFound_returns40402() throws Exception {
        mockMvc.perform(post("/api/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskId\":99999,\"author\":\"张三\",\"content\":\"x\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCode.TASK_NOT_FOUND.getCode()));
    }

    @Test
    void createComment_blankAuthor_returns400() throws Exception {
        mockMvc.perform(post("/api/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskId\":" + task.getId()
                                + ",\"author\":\"  \",\"content\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
    }

    @Test
    void listByTask_returnsCommentsOfThatTask() throws Exception {
        commentMapper.insert(new com.example.taskapi.entity.Comment(task.getId(), "甲", "评论一"));
        commentMapper.insert(new com.example.taskapi.entity.Comment(task.getId(), "乙", "评论二"));
        mockMvc.perform(get("/api/comments/by-task/" + task.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void listVO_returnsJoinedTaskTitleAndProjectName() throws Exception {
        commentMapper.insert(new com.example.taskapi.entity.Comment(task.getId(), "丙", "关联评论"));
        mockMvc.perform(get("/api/comments/vo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data[0].taskTitle").value("评论任务"))
                .andExpect(jsonPath("$.data[0].projectName").value("评论项目"))
                .andExpect(jsonPath("$.data[0].content").value("关联评论"));
    }

    @Test
    void detailComment_notFound_returns40403() throws Exception {
        mockMvc.perform(get("/api/comments/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCode.COMMENT_NOT_FOUND.getCode()));
    }

    @Test
    void updateComment_changesContent() throws Exception {
        var c = new com.example.taskapi.entity.Comment(task.getId(), "原作者", "原内容");
        commentMapper.insert(c);
        mockMvc.perform(put("/api/comments/" + c.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taskId\":" + task.getId()
                                + ",\"author\":\"新作者\",\"content\":\"新内容\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.author").value("新作者"))
                .andExpect(jsonPath("$.data.content").value("新内容"));
    }

    @Test
    void deleteComment_success() throws Exception {
        var c = new com.example.taskapi.entity.Comment(task.getId(), "作者", "内容");
        commentMapper.insert(c);
        mockMvc.perform(delete("/api/comments/" + c.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
        assertThat(commentMapper.selectById(c.getId())).isNull();
    }

    @Test
    void cascadeDeleteTask_removesItsComments() throws Exception {
        var c = new com.example.taskapi.entity.Comment(task.getId(), "作者", "会被级联删除");
        commentMapper.insert(c);
        taskService.delete(task.getId());
        assertThat(commentMapper.selectById(c.getId())).isNull();
    }
}
