package com.xiaoyang.portalservice.user.service;

import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;
import com.xiaoyang.portalservice.user.domain.dto.LoginDTO;

public interface IUserService {

    /**
     * 微信登录
     * @param loginDTO
     * @return
     */
    TokenDTO login(LoginDTO loginDTO);
}
