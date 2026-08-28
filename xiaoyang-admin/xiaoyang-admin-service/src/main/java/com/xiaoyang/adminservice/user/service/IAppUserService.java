package com.xiaoyang.adminservice.user.service;

import com.xiaoyang.adminapi.appuser.domain.dto.AppUserDTO;
import com.xiaoyang.adminapi.appuser.domain.dto.UserEditReqDTO;

/**
 * c端用户相关接口
 * @author xiaoyang
 * @since 2026-08-28
 */
public interface IAppUserService {

    /**
     * 根据openId注册用户
     * @param openId
     * @return
     */
    AppUserDTO registerByOpenId(String openId);

    /**
     * 根据openId查询用户
     * @param openId
     * @return
     */
    AppUserDTO findByOpenId(String openId);

    /**
     * 编辑用户
     * @param userEditReqDTO
     */
    void edit(UserEditReqDTO userEditReqDTO);
}
