package com.xiaoyang.adminservice.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiaoyang.adminapi.appuser.domain.dto.AppUserDTO;
import com.xiaoyang.adminapi.appuser.domain.dto.UserEditReqDTO;
import com.xiaoyang.adminservice.user.config.RabbitConfig;
import com.xiaoyang.adminservice.user.domain.entity.AppUser;
import com.xiaoyang.adminservice.user.mapper.AppUserMapper;
import com.xiaoyang.adminservice.user.service.IAppUserService;
import com.xiaoyang.commoncore.utils.AESUtil;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commondomain.domain.ResultCode;
import com.xiaoyang.commondomain.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * c端用户相关操作实现类
 * @author xiaoyang
 * @since 2026-08-28
 */
@Slf4j
@Component
@RefreshScope // 开启配置刷新
public class AppUserServiceImpl implements IAppUserService {

    @Value("${appuser.info.defaultAvatar}")
    private String defaultAvatar;

    @Autowired
    private AppUserMapper appUserMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * 根据openId注册用户
     * @param openId
     * @return
     */
    @Override
    public AppUserDTO registerByOpenId(String openId) {
        if (StringUtils.isEmpty(openId)) {
            throw new ServiceException("openId不能为空", ResultCode.INVALID_PARA.getCode());
        }
        log.info("根据openId注册用户：{}", openId);
        AppUser user = new AppUser();
        user.setOpenId(openId);
        user.setNickName("用户" + openId);
        user.setAvatar(defaultAvatar);
        appUserMapper.insert(user);

        log.info("注册用户成功：{}", user.getId());
        AppUserDTO userDTO = new AppUserDTO();
        BeanCopyUtil.copyProperties(user, userDTO);
        userDTO.setUserId(user.getId());
        return userDTO;
    }

    /**
     * 根据openId查询用户
     * @param openId
     * @return
     */
    @Override
    public AppUserDTO findByOpenId(String openId) {
        if (StringUtils.isEmpty(openId)) {
//            throw new ServiceException("openId不能为空", ResultCode.INVALID_PARA.getCode());
            log.info("openId不能为空：{}", openId);
            return null;
        }
        AppUser user = appUserMapper.selectOne(new LambdaQueryWrapper<AppUser>().eq(AppUser::getOpenId, openId));
        if (null == user) {
//            throw new ServiceException("用户不存在", ResultCode.USER_NOT_FOUND.getCode());
            log.info("用户不存在：{}", openId);
            return null;
        }
        AppUserDTO userDTO = new AppUserDTO();
        BeanCopyUtil.copyProperties(user, userDTO);
        userDTO.setUserId(user.getId());
        userDTO.setPhoneNumber(AESUtil.decryptStr(user.getPhoneNumber()));
        return userDTO;
    }

    /**
     * 编辑用户
     * @param userEditReqDTO
     */
    @Override
    public void edit(UserEditReqDTO userEditReqDTO) {
        AppUser appUser = appUserMapper.selectById(userEditReqDTO.getUserId());
        if (null == appUser) {
            throw new ServiceException("用户不存在", ResultCode.USER_NOT_FOUND.getCode());
        }
        // 修改的内容
        appUser.setNickName(userEditReqDTO.getNickName());
        appUser.setAvatar(userEditReqDTO.getAvatar());
        appUserMapper.updateById(appUser);
        log.info("编辑用户成功：{}", userEditReqDTO.getUserId());

        // 发送广播消息
        AppUserDTO userDTO = new AppUserDTO();
        BeanCopyUtil.copyProperties(appUser, userDTO);
        userDTO.setUserId(appUser.getId());
        try {
            rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE_NAME, "", userDTO);
            log.info("发送广播消息成功：{}", userDTO.getUserId());
        } catch (Exception e) {
            log.error("发送广播消息失败：{}", userDTO.getUserId(), e);
        }
    }
}
