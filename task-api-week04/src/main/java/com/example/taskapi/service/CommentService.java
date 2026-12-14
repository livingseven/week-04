package com.example.taskapi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskapi.common.BusinessException;
import com.example.taskapi.common.ErrorCode;
import com.example.taskapi.entity.Comment;
import com.example.taskapi.mapper.CommentMapper;
import com.example.taskapi.vo.CommentVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentMapper commentMapper;
    private final TaskService taskService;

    public CommentService(CommentMapper commentMapper, TaskService taskService) {
        this.commentMapper = commentMapper;
        this.taskService = taskService;
    }

    public Comment create(Long taskId, String author, String content) {
        taskService.get(taskId); // 任务不存在抛 40402
        Comment comment = new Comment(taskId, author, content);
        commentMapper.insert(comment);
        return comment;
    }

    public List<Comment> list() {
        return commentMapper.selectList(new LambdaQueryWrapper<Comment>().orderByDesc(Comment::getId));
    }

    public List<Comment> listByTask(Long taskId) {
        taskService.get(taskId);
        return commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                .eq(Comment::getTaskId, taskId)
                .orderByDesc(Comment::getId));
    }

    public Comment get(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException(ErrorCode.COMMENT_NOT_FOUND, "评论 " + id + " 不存在");
        }
        return comment;
    }

    public Comment update(Long id, String author, String content) {
        Comment comment = get(id);
        if (author != null && !author.isBlank()) {
            comment.setAuthor(author);
        }
        if (content != null && !content.isBlank()) {
            comment.setContent(content);
        }
        commentMapper.updateById(comment);
        return comment;
    }

    public boolean delete(Long id) {
        get(id);
        return commentMapper.deleteById(id) > 0;
    }

    /** 关联查询：评论 + 任务标题 + 项目名（交给 Mapper 的两级 LEFT JOIN） */
    public List<CommentVO> listVO() {
        return commentMapper.selectVOList();
    }

    public List<CommentVO> listVOByTask(Long taskId) {
        taskService.get(taskId);
        return commentMapper.selectVOListByTaskId(taskId);
    }
}
