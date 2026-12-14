package com.example.taskapi.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskapi.common.ApiResponse;
import com.example.taskapi.dto.FirstTaskRequest;
import com.example.taskapi.dto.FullChainRequest;
import com.example.taskapi.dto.ProjectRequest;
import com.example.taskapi.entity.Comment;
import com.example.taskapi.entity.Project;
import com.example.taskapi.entity.Task;
import com.example.taskapi.mapper.CommentMapper;
import com.example.taskapi.mapper.TaskMapper;
import com.example.taskapi.service.ProjectService;
import com.example.taskapi.service.TaskService;
import com.example.taskapi.vo.ChainResultVO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;
    private final TaskMapper taskMapper;
    private final CommentMapper commentMapper;

    public ProjectController(ProjectService projectService, TaskService taskService,
                             TaskMapper taskMapper, CommentMapper commentMapper) {
        this.projectService = projectService;
        this.taskService = taskService;
        this.taskMapper = taskMapper;
        this.commentMapper = commentMapper;
    }

    @Operation(summary = "新增项目")
    @PostMapping
    public ResponseEntity<ApiResponse<Project>> create(@Valid @RequestBody ProjectRequest req) {
        Project project = projectService.create(req.getName(), req.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(project));
    }

    @Operation(summary = "项目列表")
    @GetMapping
    public ApiResponse<List<Project>> list() {
        return ApiResponse.success(projectService.list());
    }

    @Operation(summary = "项目详情")
    @GetMapping("/{id}")
    public ApiResponse<Project> detail(@PathVariable Long id) {
        return ApiResponse.success(projectService.get(id));
    }

    @Operation(summary = "关联统计：项目 + 任务数 + 评论数")
    @GetMapping("/{id}/overview")
    public ApiResponse<Map<String, Object>> overview(@PathVariable Long id) {
        Project project = projectService.get(id);
        Long taskCount = taskMapper.selectCount(
                new LambdaQueryWrapper<Task>().eq(Task::getProjectId, id));
        // 评论数：先查出该项目下所有任务 id，再按任务统计评论
        List<Task> tasks = taskMapper.selectList(
                new LambdaQueryWrapper<Task>().eq(Task::getProjectId, id));
        long commentCount = 0;
        for (Task t : tasks) {
            commentCount += commentMapper.selectCount(
                    new LambdaQueryWrapper<Comment>().eq(Comment::getTaskId, t.getId()));
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("project", project);
        data.put("taskCount", taskCount);
        data.put("commentCount", commentCount);
        return ApiResponse.success(data);
    }

    @Operation(summary = "修改项目")
    @PutMapping("/{id}")
    public ApiResponse<Project> update(@PathVariable Long id, @Valid @RequestBody ProjectRequest req) {
        return ApiResponse.success(projectService.update(id, req.getName(), req.getDescription()));
    }

    @Operation(summary = "删除项目（级联删除任务与评论）")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ApiResponse.success();
    }

    @Operation(summary = "创建项目并添加首个任务（Week-03 事务）")
    @PostMapping("/with-first-task")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createWithFirstTask(
            @Valid @RequestBody FirstTaskRequest req) {
        Project project = projectService.createWithFirstTask(req);
        Map<String, Object> result = Map.of(
                "projectId", project.getId(),
                "projectName", project.getName(),
                "firstTaskTitle", req.getTaskTitle(),
                "tasks", taskService.listByProject(project.getId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @Operation(summary = "事务：一次创建 项目 + 任务 + 评论（Week-04 三级联）")
    @PostMapping("/with-full-chain")
    public ResponseEntity<ApiResponse<ChainResultVO>> createFullChain(
            @Valid @RequestBody FullChainRequest req) {
        ChainResultVO result = projectService.createFullChain(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(result));
    }

    @Operation(summary = "查看某项目下的任务")
    @GetMapping("/{id}/tasks")
    public ApiResponse<?> tasksOfProject(@PathVariable Long id) {
        return ApiResponse.success(taskService.listByProject(id));
    }
}
