package com.xiaoyang.adminservice.user.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiaoyang.adminservice.user.domain.dto.PasswordLoginDTO;
import com.xiaoyang.adminservice.user.domain.entity.User;
import com.xiaoyang.adminservice.user.mapper.UserMapper;
import com.xiaoyang.adminservice.user.service.IUserService;
import com.xiaoyang.commoncore.utils.AESUtil;
import com.xiaoyang.commondomain.domain.ResultCode;
import com.xiaoyang.commondomain.exception.ServiceException;
import com.xiaoyang.commonsecurity.domain.dto.LoginUserDTO;
import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;
import com.xiaoyang.commonsecurity.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 管理端⼈员表 服务实现类
 * @author xiaoyang
 * @since 2026-08-26
 */
@Slf4j
@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TokenService tokenService;

    /**
     * 管理员密码登录
     * @param loginDTO
     * @return
     */
    @Override
    public TokenDTO login(PasswordLoginDTO loginDTO) {
        LoginUserDTO loginUserDTO = new LoginUserDTO();

        // 手机号直接在数据库中查询
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhoneNumber, AESUtil.encryptHex(loginDTO.getPhone())));
        if (user == null) {
            throw new ServiceException(ResultCode.USER_NOT_FOUND);
        }

        // 验证密码
        // 1. 前端传入加密后的密码
        String password = AESUtil.decryptStr(loginDTO.getPassword());
        if (StringUtils.isEmpty(password)) {
            throw new ServiceException("密码解析错误");
        }
        // 2. 加密查询密码
        if (!user.getPassword().equals(DigestUtil.sha256Hex(password))) {
            // 密码错误
            throw new ServiceException(ResultCode.PASSWORD_ERROR);
        }

        // 校验用户状态
        if ("disable".equals(user.getStatus())) {
            throw new ServiceException(ResultCode.USER_DISABLE);
        }

        // 设置登录用户信息
        loginUserDTO.setUserId(user.getId());
        loginUserDTO.setUserName(user.getNickName());
        loginUserDTO.setUserFrom("sys");

        return tokenService.createToken(loginUserDTO);
    }
}
