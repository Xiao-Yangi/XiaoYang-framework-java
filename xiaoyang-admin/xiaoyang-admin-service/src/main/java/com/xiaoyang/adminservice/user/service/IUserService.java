package com.xiaoyang.adminservice.user.service;

import com.xiaoyang.adminservice.user.domain.dto.PasswordLoginDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserListReqDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserLoginDTO;
import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;

import java.util.List;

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

    /**
     * 获取用户列表
     * @param userListReqDTO
     * @return
     */
    List<UserDTO> getUserList(UserListReqDTO userListReqDTO);

    /**
     * 获取当前登录用户信息
     * @return
     */
    UserLoginDTO getLoginUser();
}
