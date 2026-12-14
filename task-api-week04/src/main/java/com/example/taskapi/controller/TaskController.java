package com.example.taskapi.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.taskapi.common.ApiResponse;
import com.example.taskapi.dto.TaskRequest;
import com.example.taskapi.entity.Task;
import com.example.taskapi.service.CommentService;
import com.example.taskapi.service.TaskService;
import com.example.taskapi.vo.TaskDetailVO;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;
    private final CommentService commentService;

    public TaskController(TaskService taskService, CommentService commentService) {
        this.taskService = taskService;
        this.commentService = commentService;
    }

    @Operation(summary = "新增任务")
    @PostMapping
    public ResponseEntity<ApiResponse<Task>> create(@Valid @RequestBody TaskRequest req) {
        Task task = taskService.create(req.getProjectId(), req.getTitle(), req.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(task));
    }

    @Operation(summary = "任务列表（全部）")
    @GetMapping
    public ApiResponse<List<Task>> list() {
        return ApiResponse.success(taskService.list());
    }

    @Operation(summary = "分页 + 条件查询：pageNo/pageSize/projectId/completed/title")
    @GetMapping("/page")
    public ApiResponse<IPage<Task>> page(
            @RequestParam(defaultValue = "1") long pageNo,
            @RequestParam(defaultValue = "10") long pageSize,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) String title) {
        return ApiResponse.success(taskService.page(pageNo, pageSize, projectId, completed, title));
    }

    @Operation(summary = "关联详情：任务 + 项目名 + 该任务的评论列表")
    @GetMapping("/{id}/detail")
    public ApiResponse<TaskDetailVO> detailWithComments(@PathVariable Long id) {
        TaskDetailVO vo = taskService.detailBase(id);
        vo.setComments(commentService.listVOByTask(id));
        return ApiResponse.success(vo);
    }

    @Operation(summary = "状态修改：只改 completed")
    @PatchMapping("/{id}/status")
    public ApiResponse<Task> changeStatus(@PathVariable Long id,
                                          @RequestParam Boolean completed) {
        return ApiResponse.success(taskService.changeStatus(id, completed));
    }

    @Operation(summary = "任务详情")
    @GetMapping("/{id}")
    public ApiResponse<Task> detail(@PathVariable Long id) {
        return ApiResponse.success(taskService.get(id));
    }

    @Operation(summary = "修改任务")
    @PutMapping("/{id}")
    public ApiResponse<Task> update(@PathVariable Long id, @Valid @RequestBody TaskRequest req) {
        return ApiResponse.success(taskService.update(id, req.getTitle(), req.getDescription(), req.getCompleted()));
    }

    @Operation(summary = "删除任务（级联删除其评论）")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        taskService.delete(id);
        return ApiResponse.success();
    }
}
