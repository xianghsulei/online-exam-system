package com.onlineexam.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.onlineexam.entity.User;

/**
 * 用户表 Mapper
 * 继承 BaseMapper 自动获得单表增删改查能力（insert/selectById/updateById 等），无需写 SQL
 */
public interface UserMapper extends BaseMapper<User> {
}
