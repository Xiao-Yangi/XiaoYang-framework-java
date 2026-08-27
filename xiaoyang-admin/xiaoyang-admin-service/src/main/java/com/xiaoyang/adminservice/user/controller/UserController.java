package com.xiaoyang.adminservice.user.controller;

import com.xiaoyang.adminservice.user.domain.dto.PasswordLoginDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserDTO;
import com.xiaoyang.commondomain.domain.vo.TokenVO;
import com.xiaoyang.adminservice.user.service.IUserService;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commondomain.domain.R;
import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户服务相关接口
 * @author xiaoyang
 * @since 2026-08-26
 */
@Slf4j
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userService;

    /**
     * 管理员密码登录
     * @param loginDTO
     * @return
     */
    @PostMapping("/login")
    public R<TokenVO> login(@RequestBody @Validated PasswordLoginDTO loginDTO) {
        log.info("管理员密码登录请求参数: {}", loginDTO);
        TokenVO tokenVO = new TokenVO();
        TokenDTO tokenDTO = userService.login(loginDTO);
        BeanCopyUtil.copyProperties(tokenDTO, tokenVO);

        return R.ok(tokenVO);
    }

    /**
     * 添加或编辑用户
     * 超级管理员操作
     * @param userDTO
     * @return
     */
    @PostMapping("/add_enit")
    public R<Long> addOrEditUser(@RequestBody @Validated UserDTO userDTO) {
        return R.ok(userService.addOrEditUser(userDTO));
    }
}
