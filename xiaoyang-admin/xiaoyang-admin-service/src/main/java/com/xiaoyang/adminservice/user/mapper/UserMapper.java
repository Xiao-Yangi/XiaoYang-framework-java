package com.xiaoyang.adminservice.user.mapper;

import com.xiaoyang.adminservice.user.domain.entity.User;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理端⼈员表 Mapper 接口
 * @author xiaoyang
 * @since 2026-08-26
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

}
