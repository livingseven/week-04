package com.example.taskapi.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.taskapi.common.BusinessException;
import com.example.taskapi.common.ErrorCode;
import com.example.taskapi.entity.Project;
import com.example.taskapi.entity.Task;
import com.example.taskapi.mapper.TaskMapper;
import com.example.taskapi.vo.CommentVO;
import com.example.taskapi.vo.TaskDetailVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TaskService {

    private final TaskMapper taskMapper;
    private final ProjectService projectService;

    // 构造器注入。注意 CommentService 依赖 TaskService，这里不能反向注入 CommentService，
    // 否则会循环依赖。任务详情的评论列表改由 Controller 组合两个 Service 完成。
    public TaskService(TaskMapper taskMapper, ProjectService projectService) {
        this.taskMapper = taskMapper;
        this.projectService = projectService;
    }

    public Task create(Long projectId, String title, String description) {
        projectService.get(projectId);
        Task task = new Task(projectId, title, description);
        taskMapper.insert(task);
        return task;
    }

    public List<Task> list() {
        return taskMapper.selectList(new LambdaQueryWrapper<Task>().orderByDesc(Task::getId));
    }

    public Task get(Long id) {
        Task task = taskMapper.selectById(id);
        if (task == null) {
            throw new BusinessException(ErrorCode.TASK_NOT_FOUND, "任务 " + id + " 不存在");
        }
        return task;
    }

    public Task update(Long id, String title, String description, Boolean completed) {
        Task task = get(id);
        if (title != null && !title.isBlank()) {
            task.setTitle(title);
        }
        if (description != null) {
            task.setDescription(description);
        }
        if (completed != null) {
            task.setCompleted(completed);
        }
        taskMapper.updateById(task);
        return task;
    }

    /** 状态修改：只改 completed 一个字段，不动其他信息 */
    public Task changeStatus(Long id, Boolean completed) {
        Task task = get(id);
        task.setCompleted(completed);
        taskMapper.updateById(task);
        return task;
    }

    public boolean delete(Long id) {
        get(id);
        return taskMapper.deleteById(id) > 0;
    }

    /** 分页 + 条件查询（沿用 Week-03） */
    public IPage<Task> page(long pageNo, long pageSize, Long projectId, Boolean completed, String title) {
        Page<Task> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<Task> qw = new LambdaQueryWrapper<Task>()
                .eq(projectId != null, Task::getProjectId, projectId)
                .eq(completed != null, Task::getCompleted, completed)
                .like(title != null && !title.isBlank(), Task::getTitle, title)
                .orderByDesc(Task::getId);
        return taskMapper.selectPage(page, qw);
    }

    public List<Task> listByProject(Long projectId) {
        projectService.get(projectId);
        return taskMapper.selectList(new LambdaQueryWrapper<Task>()
                .eq(Task::getProjectId, projectId)
                .orderByDesc(Task::getId));
    }

    /** 任务详情基础信息（关联项目名在 Controller 层补，避免循环依赖） */
    public TaskDetailVO detailBase(Long id) {
        Task task = get(id);
        Project project = projectService.get(task.getProjectId());
        TaskDetailVO vo = new TaskDetailVO();
        vo.setId(task.getId());
        vo.setTitle(task.getTitle());
        vo.setDescription(task.getDescription());
        vo.setCompleted(task.getCompleted());
        vo.setProjectId(project.getId());
        vo.setProjectName(project.getName());
        vo.setComments(new ArrayList<>());
        return vo;
    }
}
