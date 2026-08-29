package com.xiaoyang.portalservice.user.service.impl;

import com.xiaoyang.adminapi.appuser.domain.dto.UserEditReqDTO;
import com.xiaoyang.adminapi.appuser.domain.vo.AppUserVO;
import com.xiaoyang.adminapi.appuser.feign.AppUserFeignClient;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commoncore.utils.ServletUtil;
import com.xiaoyang.commondomain.constants.CommonConstants;
import com.xiaoyang.commondomain.domain.R;
import com.xiaoyang.commondomain.domain.ResultCode;
import com.xiaoyang.commondomain.exception.ServiceException;
import com.xiaoyang.commonsecurity.domain.dto.LoginUserDTO;
import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;
import com.xiaoyang.commonsecurity.service.TokenService;
import com.xiaoyang.commonsecurity.util.JwtUtils;
import com.xiaoyang.commonsecurity.util.SecurityUtil;
import com.xiaoyang.portalservice.user.domain.dto.AppUserLoginDTO;
import com.xiaoyang.portalservice.user.domain.dto.LoginDTO;
import com.xiaoyang.portalservice.user.domain.dto.WechatLoginDTO;
import com.xiaoyang.portalservice.user.service.IUserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    private AppUserFeignClient appUserFeignClient;

    @Autowired
    private TokenService tokenService;

    /**
     * 微信登录
     * @param loginDTO
     * @return
     */
    @Override
    public TokenDTO login(LoginDTO loginDTO) {
        LoginUserDTO loginUserDTO = new LoginUserDTO();

        // 判断登录类型
        if (loginDTO instanceof WechatLoginDTO wechatLoginDTO) {
            // 微信登录
            loginByWechat(wechatLoginDTO, loginUserDTO);
        }

        log.info("登录用户: {}", loginUserDTO);
        loginUserDTO.setUserFrom(CommonConstants.USER_FROM_APP);

        return tokenService.createToken(loginUserDTO);
    }

    /**
     * 编辑用户
     * @param userEditReqDTO
     */
    @Override
    public void edit(UserEditReqDTO userEditReqDTO) {
        R<Void> result = appUserFeignClient.edit(userEditReqDTO);
        if (null == result || result.getCode() != ResultCode.SUCCESS.getCode()) {
            throw new ServiceException("编辑用户失败");
        }
    }

    /**
     * 获取当前登录用户信息
     * @return
     */
    @Override
    public AppUserLoginDTO getLoginUser() {
        LoginUserDTO loginUser = tokenService.getLoginUser();
        log.info("当前登录用户: {}", loginUser.getUserId());
        if (null == loginUser) {
            throw new ServiceException("用户未登录");
        }
        // 远程调用--根据id查询用户
        R<AppUserVO> result = appUserFeignClient.findById(loginUser.getUserId());
        log.info("根据id查询用户: {}", result.getData());
        if (result == null || result.getCode() != ResultCode.SUCCESS.getCode() || result.getData() == null) {
            throw new ServiceException("用户不存在");
        }

        // 对象转换
        AppUserLoginDTO appUserLoginDTO = new AppUserLoginDTO();
        BeanCopyUtil.copyProperties(loginUser, appUserLoginDTO);
        BeanCopyUtil.copyProperties(result.getData(), appUserLoginDTO);
        return appUserLoginDTO;
    }

    /**
     * 用户退出登录
     * @return
     */
    @Override
    public void logout() {
        // 在请求头中获取token
        String token = SecurityUtil.getToken();
        if (StringUtils.isEmpty(token)) {
            throw new ServiceException("用户未登录");
        }
        // 在缓存中删除用户信息
        String userId = JwtUtils.getUserId(token);
        String userName = JwtUtils.getUserName(token);
        log.info("{}退出了，用户id:{}", userName, userId);
        tokenService.delLoginUser(token);
    }

    /**
     * 微信登录
     * @param wechatLoginDTO
     * @param loginUserDTO
     */
    private void loginByWechat(WechatLoginDTO wechatLoginDTO, LoginUserDTO loginUserDTO) {
        log.info("微信登录, openId: {}", wechatLoginDTO.getOpenId());
        // 根据openId查询用户信息
        AppUserVO appUserVO = null;
        R<AppUserVO> result = appUserFeignClient.findByOpenId(wechatLoginDTO.getOpenId());
        if (null == result || result.getCode() != ResultCode.SUCCESS.getCode() || result.getData() == null) {
            log.info("用户不存在，开始注册用户");
            appUserVO = register(wechatLoginDTO);
        } else {
            appUserVO = result.getData();
        }
        log.info("用户存在，开始登录");
        loginUserDTO.setUserId(appUserVO.getUserId());
        loginUserDTO.setUserName(appUserVO.getNickName());
    }

    /**
     * 注册用户
     * @param loginDTO
     * @return
     */
    private AppUserVO register(LoginDTO loginDTO) {
        R<AppUserVO> result = null;
        if (loginDTO instanceof WechatLoginDTO wechatLoginDTO) {
            // 微信注册逻辑
            result = appUserFeignClient.registerByOpenId(wechatLoginDTO.getOpenId());
            if (result == null || result.getCode() != ResultCode.SUCCESS.getCode() || result.getData() == null) {
                log.info("微信注册失败");
                return null;
            }
        }
        return null == result ? null : result.getData();
    }
}
