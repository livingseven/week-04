package com.example.taskapi.controller;

import com.example.taskapi.common.ErrorCode;
import com.example.taskapi.entity.Project;
import com.example.taskapi.mapper.CommentMapper;
import com.example.taskapi.mapper.ProjectMapper;
import com.example.taskapi.mapper.TaskMapper;
import com.example.taskapi.service.ProjectService;
import com.example.taskapi.service.TaskService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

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
class ProjectControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ProjectMapper projectMapper;
    @Autowired TaskMapper taskMapper;
    @Autowired CommentMapper commentMapper;
    @Autowired ProjectService projectService;
    @Autowired TaskService taskService;

    @BeforeEach
    void clean() {
        // 子表先删：评论 -> 任务 -> 项目，避免外键约束干扰
        commentMapper.delete(null);
        taskMapper.delete(null);
        projectMapper.delete(null);
    }

    @Test
    void createProject_success_returns201AndId() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"项目A\",\"description\":\"描述A\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.name").value("项目A"))
                .andReturn();
        assertThat(result.getResponse().getContentAsString()).contains("timestamp");
    }

    @Test
    void createProject_blankName_returns400() throws Exception {
        mockMvc.perform(post("/api/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"  \",\"description\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
    }

    @Test
    void listProjects_returnsWrappedArray() throws Exception {
        projectService.create("项目B", "b");
        projectService.create("项目C", "c");
        mockMvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.length()").value(2));
    }

    @Test
    void detailProject_notFound_returns40401() throws Exception {
        mockMvc.perform(get("/api/projects/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCode.PROJECT_NOT_FOUND.getCode()));
    }

    @Test
    void updateProject_changesName() throws Exception {
        Project p = projectService.create("旧名", "d");
        mockMvc.perform(put("/api/projects/" + p.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"新名\",\"description\":\"d2\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("新名"));
    }

    @Test
    void deleteProject_success() throws Exception {
        Project p = projectService.create("待删", "d");
        mockMvc.perform(delete("/api/projects/" + p.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    void createWithFirstTask_commit_bothPersisted() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "projectName", "事务项目",
                "projectDescription", "desc",
                "taskTitle", "首个任务"));
        mockMvc.perform(post("/api/projects/with-first-task")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.projectId").exists())
                .andExpect(jsonPath("$.data.tasks.length()").value(1))
                .andExpect(jsonPath("$.data.tasks[0].title").value("首个任务"));
    }

    @Test
    void createFullChain_commit_allThreePersisted() throws Exception {
        String body = objectMapper.writeValueAsString(Map.of(
                "projectName", "全链路项目",
                "projectDescription", "desc",
                "taskTitle", "链上任务",
                "commentAuthor", "张三",
                "commentContent", "链上评论"));
        mockMvc.perform(post("/api/projects/with-full-chain")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.projectId").exists())
                .andExpect(jsonPath("$.data.taskId").exists())
                .andExpect(jsonPath("$.data.commentId").exists())
                .andExpect(jsonPath("$.data.commentContent").value("链上评论"));
    }

    @Test
    void overview_returnsProjectTaskAndCommentCounts() throws Exception {
        Project p = projectService.create("统计项目", "d");
        var t = taskService.create(p.getId(), "统计任务", "d");
        var c = new com.example.taskapi.entity.Comment(t.getId(), "李四", "一条评论");
        commentMapper.insert(c);
        mockMvc.perform(get("/api/projects/" + p.getId() + "/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.project.name").value("统计项目"))
                .andExpect(jsonPath("$.data.taskCount").value(1))
                .andExpect(jsonPath("$.data.commentCount").value(1));
    }
}
