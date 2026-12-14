package com.example.taskapi.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.taskapi.entity.Project;

// 继承 BaseMapper 即自带 insert/deleteById/updateById/selectById/selectList/selectPage
// 不需要写任何 XML
public interface ProjectMapper extends BaseMapper<Project> {
}
