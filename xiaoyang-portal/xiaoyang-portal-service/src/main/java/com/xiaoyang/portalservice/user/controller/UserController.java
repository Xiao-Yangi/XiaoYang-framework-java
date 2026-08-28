package com.xiaoyang.portalservice.user.controller;

import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commondomain.domain.R;
import com.xiaoyang.commondomain.domain.vo.TokenVO;
import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;
import com.xiaoyang.portalservice.user.domain.dto.WechatLoginDTO;
import com.xiaoyang.portalservice.user.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userService;

    /**
     * 微信注册登录
     * @param wechatLoginDTO
     * @return
     */
    @PostMapping("/login/wechat")
    public R<TokenVO> login(@RequestBody @Validated WechatLoginDTO wechatLoginDTO) {
        TokenDTO tokenDTO = userService.login(wechatLoginDTO);
        TokenVO result = new TokenVO();
        BeanCopyUtil.copyProperties(tokenDTO, result);
        return R.ok(result);
    }
}
