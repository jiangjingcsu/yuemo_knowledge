package com.yuemo.knowledge.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yuemo.knowledge.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
