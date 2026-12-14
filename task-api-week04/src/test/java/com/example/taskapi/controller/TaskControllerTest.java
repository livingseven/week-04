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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TaskControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ProjectMapper projectMapper;
    @Autowired TaskMapper taskMapper;
    @Autowired CommentMapper commentMapper;
    @Autowired ProjectService projectService;
    @Autowired TaskService taskService;

    @BeforeEach
    void clean() {
        commentMapper.delete(null);
        taskMapper.delete(null);
        projectMapper.delete(null);
    }

    @Test
    void createTask_success_returns201WithTask() throws Exception {
        Project p = projectService.create("项目T", "t");
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectId\":" + p.getId()
                                + ",\"title\":\"写周报\",\"description\":\"周五前\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.title").value("写周报"))
                .andExpect(jsonPath("$.data.completed").value(false));
    }

    @Test
    void createTask_invalidBody_returns400() throws Exception {
        Project p = projectService.create("项目T", "t");
        mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"projectId\":" + p.getId() + ",\"title\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(ErrorCode.PARAM_INVALID.getCode()));
    }

    @Test
    void detailTask_notFound_returns40402() throws Exception {
        mockMvc.perform(get("/api/tasks/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(ErrorCode.TASK_NOT_FOUND.getCode()));
    }

    @Test
    void page_returnsPagedResult() throws Exception {
        Project p = projectService.create("分页项目", "p");
        for (int i = 1; i <= 5; i++) {
            taskService.create(p.getId(), "任务" + i, "d" + i);
        }
        mockMvc.perform(get("/api/tasks/page")
                        .param("pageNo", "1").param("pageSize", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.records.length()").value(2))
                .andExpect(jsonPath("$.data.total").value(5))
                .andExpect(jsonPath("$.data.pages").value(3));
    }

    @Test
    void page_withTitleCondition_filtersByLike() throws Exception {
        Project p = projectService.create("筛选项目", "p");
        taskService.create(p.getId(), "写周报", "d");
        taskService.create(p.getId(), "写代码", "d");
        taskService.create(p.getId(), "读论文", "d");
        mockMvc.perform(get("/api/tasks/page")
                        .param("pageNo", "1").param("pageSize", "10")
                        .param("title", "写"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(2));
    }

    @Test
    void page_withCompletedCondition_filters() throws Exception {
        Project p = projectService.create("状态项目", "p");
        Task t1 = taskService.create(p.getId(), "已完成", "d");
        taskService.create(p.getId(), "未完成", "d");
        t1.setCompleted(true);
        taskMapper.updateById(t1);
        mockMvc.perform(get("/api/tasks/page")
                        .param("pageNo", "1").param("pageSize", "10")
                        .param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.records[0].title").value("已完成"));
    }

    @Test
    void changeStatus_onlyUpdatesCompleted() throws Exception {
        Project p = projectService.create("状态修改项目", "d");
        Task t = taskService.create(p.getId(), "待办", "d");
        mockMvc.perform(patch("/api/tasks/" + t.getId() + "/status")
                        .param("completed", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.completed").value(true))
                .andExpect(jsonPath("$.data.title").value("待办"));
    }

    @Test
    void detailWithComments_returnsProjectNameAndComments() throws Exception {
        Project p = projectService.create("关联项目", "d");
        Task t = taskService.create(p.getId(), "关联任务", "d");
        commentMapper.insert(new com.example.taskapi.entity.Comment(t.getId(), "王五", "评论内容"));
        mockMvc.perform(get("/api/tasks/" + t.getId() + "/detail"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.projectName").value("关联项目"))
                .andExpect(jsonPath("$.data.comments.length()").value(1))
                .andExpect(jsonPath("$.data.comments[0].content").value("评论内容"));
    }
}
