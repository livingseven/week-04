package com.example.taskapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.taskapi.entity.Comment;
import com.example.taskapi.vo.CommentVO;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 关联查询（两级 LEFT JOIN）：评论 + 任务标题 + 项目名。
     * - comment.task_id = task.id
     * - task.project_id = project.id
     * 用 LEFT JOIN 而不是 INNER JOIN：即使关联数据缺失，评论也不会凭空消失。
     * 列别名用下划线，配合 map-underscore-to-camel-case 自动映射到 VO 驼峰字段。
     */
    @Select("""
            SELECT c.id, c.task_id, c.author, c.content, c.created_at,
                   t.title AS task_title,
                   t.project_id,
                   p.name AS project_name
            FROM comments c
            LEFT JOIN task t ON c.task_id = t.id
            LEFT JOIN project p ON t.project_id = p.id
            ORDER BY c.id DESC
            """)
    List<CommentVO> selectVOList();

    /** 按任务过滤的关联查询 */
    @Select("""
            SELECT c.id, c.task_id, c.author, c.content, c.created_at,
                   t.title AS task_title,
                   t.project_id,
                   p.name AS project_name
            FROM comments c
            LEFT JOIN task t ON c.task_id = t.id
            LEFT JOIN project p ON t.project_id = p.id
            WHERE c.task_id = #{taskId}
            ORDER BY c.id DESC
            """)
    List<CommentVO> selectVOListByTaskId(@Param("taskId") Long taskId);
}
