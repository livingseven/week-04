package com.example.taskapi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskapi.dto.FullChainRequest;
import com.example.taskapi.entity.Project;
import com.example.taskapi.entity.Task;
import com.example.taskapi.mapper.CommentMapper;
import com.example.taskapi.mapper.ProjectMapper;
import com.example.taskapi.mapper.TaskMapper;
import com.example.taskapi.vo.ChainResultVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

// 事务测试：验证「项目 + 任务 + 评论」三级联插入要么全成功、要么全回滚
@SpringBootTest
@ActiveProfiles("test")
class TransactionRollbackTest {

    @Autowired ProjectService projectService;
    @Autowired ProjectMapper projectMapper;
    @Autowired TaskMapper taskMapper;
    @Autowired CommentMapper commentMapper;
    @Autowired PlatformTransactionManager transactionManager;

    @BeforeEach
    void clean() {
        commentMapper.delete(null);
        taskMapper.delete(null);
        projectMapper.delete(null);
    }

    private FullChainRequest req(String name) {
        FullChainRequest r = new FullChainRequest();
        r.setProjectName(name);
        r.setProjectDescription("回滚测试描述");
        r.setTaskTitle("回滚测试任务");
        r.setCommentAuthor("测试员");
        r.setCommentContent("回滚测试评论");
        return r;
    }

    @Test
    void shouldRollbackAllThreeWhenExceptionThrown() {
        String name = "三级联回滚项目";
        TransactionTemplate template = new TransactionTemplate(transactionManager);

        assertThatThrownBy(() -> template.executeWithoutResult(
                status -> projectService.createFullChainThenThrow(req(name))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("故意抛异常");

        // 三条记录都不该留在数据库
        assertThat(projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getName, name))).isZero();
        assertThat(taskMapper.selectCount(
                new LambdaQueryWrapper<Task>().eq(Task::getTitle, "回滚测试任务"))).isZero();
        assertThat(commentMapper.selectCount(
                new LambdaQueryWrapper<com.example.taskapi.entity.Comment>()
                        .eq(com.example.taskapi.entity.Comment::getContent, "回滚测试评论"))).isZero();
    }

    @Test
    void shouldCommitAllThreeWhenNoException() {
        ChainResultVO result = projectService.createFullChain(req("三级联提交项目"));
        assertThat(result.getProjectId()).isNotNull();
        assertThat(result.getTaskId()).isNotNull();
        assertThat(result.getCommentId()).isNotNull();
        assertThat(taskMapper.selectCount(null)).isEqualTo(1L);
        assertThat(commentMapper.selectCount(null)).isEqualTo(1L);
    }

    @Test
    void shouldRollbackProjectWhenExceptionThrown_week03() {
        String name = "回滚测试项目";
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        assertThatThrownBy(() -> template.executeWithoutResult(
                status -> projectService.createProjectThenThrow(name)))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("故意抛异常");
        assertThat(projectMapper.selectCount(
                new LambdaQueryWrapper<Project>().eq(Project::getName, name))).isZero();
    }

    @Test
    void shouldCommitWhenNoException_week03() {
        Long before = projectMapper.selectCount(null);
        projectService.create("正常提交项目", "d");
        assertThat(projectMapper.selectCount(null)).isEqualTo(before + 1);
    }
}
