package com.xiaoyang.adminservice.user.service;

import com.xiaoyang.adminservice.user.domain.dto.PasswordLoginDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserDTO;
import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;

/**
 * 管理端⼈员表 服务类
 * @author xiaoyang
 * @since 2026-08-26
 */
public interface IUserService {

    /**
     * 管理员密码登录
     * @param loginDTO
     * @return
     */
    TokenDTO login(PasswordLoginDTO loginDTO);

    /**
     * 添加或编辑用户
     * @param userDTO
     * @return
     */
    Long addOrEditUser(UserDTO userDTO);
}
