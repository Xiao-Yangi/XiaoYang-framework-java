package com.xiaoyang.adminservice.user.controller;

import com.xiaoyang.adminservice.user.domain.dto.PasswordLoginDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserListReqDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserLoginDTO;
import com.xiaoyang.adminservice.user.domain.vo.UserLoginVO;
import com.xiaoyang.adminservice.user.domain.vo.UserVO;
import com.xiaoyang.commondomain.domain.vo.TokenVO;
import com.xiaoyang.adminservice.user.service.IUserService;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commondomain.domain.R;
import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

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

    /**
     * 获取用户列表
     * @param userListReqDTO
     * @return
     */
    @PostMapping("list")
    public R<List<UserVO>> getUserList(@RequestBody UserListReqDTO userListReqDTO) {
        List<UserDTO> userDTOList = userService.getUserList(userListReqDTO);
        List<UserVO> result = new ArrayList<>();
        for (UserDTO userDTO : userDTOList) {
            UserVO userVO = new UserVO();
            BeanCopyUtil.copyProperties(userDTO, userVO);
            userVO.setId(userDTO.getUserId());
            result.add(userVO);
        }
        return R.ok(result);
    }

    /**
     * 获取当前登录用户信息
     * @return
     */
    @GetMapping("/login_info/get")
    public R<UserLoginVO> getLoginUser() {
        UserLoginDTO userLoginDTO = userService.getLoginUser();
        UserLoginVO result = new UserLoginVO();
        BeanCopyUtil.copyProperties(userLoginDTO, result);
        return R.ok(result);
    }
}
