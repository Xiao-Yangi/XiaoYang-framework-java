package com.xiaoyang.adminservice.user.mapper;

import com.xiaoyang.adminservice.user.domain.entity.AppUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * 应用端人员表 Mapper 接口
 * @author xiaoyang
 * @since 2026-08-28
 */
@Mapper
public interface AppUserMapper extends BaseMapper<AppUser> {

}
