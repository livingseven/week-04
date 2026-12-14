package com.example.taskapi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.taskapi.common.BusinessException;
import com.example.taskapi.common.ErrorCode;
import com.example.taskapi.dto.FirstTaskRequest;
import com.example.taskapi.dto.FullChainRequest;
import com.example.taskapi.entity.Comment;
import com.example.taskapi.entity.Project;
import com.example.taskapi.entity.Task;
import com.example.taskapi.mapper.CommentMapper;
import com.example.taskapi.mapper.ProjectMapper;
import com.example.taskapi.mapper.TaskMapper;
import com.example.taskapi.vo.ChainResultVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProjectService {

    private final ProjectMapper projectMapper;
    private final TaskMapper taskMapper;
    private final CommentMapper commentMapper;

    public ProjectService(ProjectMapper projectMapper, TaskMapper taskMapper, CommentMapper commentMapper) {
        this.projectMapper = projectMapper;
        this.taskMapper = taskMapper;
        this.commentMapper = commentMapper;
    }

    public Project create(String name, String description) {
        Project project = new Project(name, description);
        projectMapper.insert(project);
        return project;
    }

    public List<Project> list() {
        return projectMapper.selectList(new LambdaQueryWrapper<Project>().orderByDesc(Project::getId));
    }

    public Project get(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND, "项目 " + id + " 不存在");
        }
        return project;
    }

    public Project update(Long id, String name, String description) {
        Project project = get(id);
        if (name != null && !name.isBlank()) {
            project.setName(name);
        }
        if (description != null) {
            project.setDescription(description);
        }
        projectMapper.updateById(project);
        return project;
    }

    public boolean delete(Long id) {
        get(id);
        // 外键级联：删项目 -> 删任务 -> 删评论，一条 SQL 搞定
        return projectMapper.deleteById(id) > 0;
    }

    /** Week-03 的事务：创建项目 + 首个任务 */
    @Transactional(rollbackFor = Exception.class)
    public Project createWithFirstTask(FirstTaskRequest req) {
        Project project = new Project(req.getProjectName(), req.getProjectDescription());
        projectMapper.insert(project);
        Task firstTask = new Task(project.getId(), req.getTaskTitle(), "由事务自动创建的首个任务");
        taskMapper.insert(firstTask);
        return project;
    }

    /**
     * Week-04 新事务场景：一次创建 项目 + 任务 + 评论（三级联）。
     * @Transactional 保证三步全成功或全失败，任一步抛异常整段回滚。
     */
    @Transactional(rollbackFor = Exception.class)
    public ChainResultVO createFullChain(FullChainRequest req) {
        Project project = new Project(req.getProjectName(), req.getProjectDescription());
        projectMapper.insert(project); // id 回填

        Task task = new Task(project.getId(), req.getTaskTitle(), "由事务自动创建的任务");
        taskMapper.insert(task);       // id 回填

        Comment comment = new Comment(task.getId(), req.getCommentAuthor(), req.getCommentContent());
        commentMapper.insert(comment); // id 回填

        return new ChainResultVO(project.getId(), project.getName(),
                task.getId(), task.getTitle(), comment.getId(), comment.getContent());
    }

    /** 供事务回滚测试：插入三条记录后立刻抛异常，验证全部回滚 */
    @Transactional(rollbackFor = Exception.class)
    public void createFullChainThenThrow(FullChainRequest req) {
        Project project = new Project(req.getProjectName(), req.getProjectDescription());
        projectMapper.insert(project);

        Task task = new Task(project.getId(), req.getTaskTitle(), "这个事务应当回滚");
        taskMapper.insert(task);

        Comment comment = new Comment(task.getId(), req.getCommentAuthor(), req.getCommentContent());
        commentMapper.insert(comment);

        throw new IllegalStateException("故意抛异常，验证三级联事务回滚");
    }

    /** Week-03 保留：插入项目后抛异常，验证回滚 */
    @Transactional(rollbackFor = Exception.class)
    public Long createProjectThenThrow(String name) {
        Project project = new Project(name, "这个事务应当回滚");
        projectMapper.insert(project);
        throw new IllegalStateException("故意抛异常，验证事务回滚");
    }
}
