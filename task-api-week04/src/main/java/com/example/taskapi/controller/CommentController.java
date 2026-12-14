package com.example.taskapi.controller;

import com.example.taskapi.common.ApiResponse;
import com.example.taskapi.dto.CommentRequest;
import com.example.taskapi.entity.Comment;
import com.example.taskapi.service.CommentService;
import com.example.taskapi.vo.CommentVO;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @Operation(summary = "新增评论")
    @PostMapping
    public ResponseEntity<ApiResponse<Comment>> create(@Valid @RequestBody CommentRequest req) {
        Comment comment = commentService.create(req.getTaskId(), req.getAuthor(), req.getContent());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(comment));
    }

    @Operation(summary = "评论列表（全部）")
    @GetMapping
    public ApiResponse<List<Comment>> list() {
        return ApiResponse.success(commentService.list());
    }

    @Operation(summary = "某任务下的评论")
    @GetMapping("/by-task/{taskId}")
    public ApiResponse<List<Comment>> listByTask(@PathVariable Long taskId) {
        return ApiResponse.success(commentService.listByTask(taskId));
    }

    @Operation(summary = "关联查询：评论 + 任务标题 + 项目名（两级 JOIN）")
    @GetMapping("/vo")
    public ApiResponse<List<CommentVO>> listVO(
            @RequestParam(required = false) Long taskId) {
        return ApiResponse.success(taskId == null
                ? commentService.listVO() : commentService.listVOByTask(taskId));
    }

    @Operation(summary = "评论详情")
    @GetMapping("/{id}")
    public ApiResponse<Comment> detail(@PathVariable Long id) {
        return ApiResponse.success(commentService.get(id));
    }

    @Operation(summary = "修改评论")
    @PutMapping("/{id}")
    public ApiResponse<Comment> update(@PathVariable Long id, @Valid @RequestBody CommentRequest req) {
        return ApiResponse.success(commentService.update(id, req.getAuthor(), req.getContent()));
    }

    @Operation(summary = "删除评论")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        commentService.delete(id);
        return ApiResponse.success();
    }
}
