package com.xiaoyang.adminservice.user.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiaoyang.adminservice.config.service.ISysDictionaryTypeService;
import com.xiaoyang.adminservice.user.domain.dto.PasswordLoginDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserListReqDTO;
import com.xiaoyang.adminservice.user.domain.dto.UserLoginDTO;
import com.xiaoyang.adminservice.user.domain.entity.User;
import com.xiaoyang.adminservice.user.mapper.UserMapper;
import com.xiaoyang.adminservice.user.service.IUserService;
import com.xiaoyang.commoncore.utils.AESUtil;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commondomain.constants.CommonConstants;
import com.xiaoyang.commondomain.domain.ResultCode;
import com.xiaoyang.commondomain.exception.ServiceException;
import com.xiaoyang.commonsecurity.domain.dto.LoginUserDTO;
import com.xiaoyang.commonsecurity.domain.dto.TokenDTO;
import com.xiaoyang.commonsecurity.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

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

    @Autowired
    private ISysDictionaryTypeService dictionaryTypeService;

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
        if (CommonConstants.USER_STATUS_DISABLE.equals(user.getStatus())) {
            throw new ServiceException(ResultCode.USER_DISABLE);
        }

        // 设置登录用户信息
        loginUserDTO.setUserId(user.getId());
        loginUserDTO.setUserName(user.getNickName());
        loginUserDTO.setUserFrom(CommonConstants.USER_FROM_SYS);

        return tokenService.createToken(loginUserDTO);
    }

    /**
     * 添加或编辑用户
     * @param userDTO
     * @return
     */
    @Override
    public Long addOrEditUser(UserDTO userDTO) {
        User user = new User();

        // id为空时执行新增操作
        if (null == userDTO.getUserId()) {
            // 新增用户
            if (!userDTO.checkPassword()) {
                throw new ServiceException("密码为空或者密码长度小于8位", ResultCode.INVALID_PARA.getCode());
            }

            User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getPhoneNumber,
                    AESUtil.encryptHex(userDTO.getPhoneNumber())));
            // 校验手机号是否存在
            if (null != existUser) {
                throw new ServiceException("手机号已存在", ResultCode.INVALID_PARA.getCode());
            }

            // 校验身份是否合法
            if (StringUtils.isEmpty(userDTO.getIdentity()) || null == dictionaryTypeService.selectDictDataByKey(userDTO.getIdentity())) {
                throw new ServiceException("身份不存在", ResultCode.INVALID_PARA.getCode());
            }

            user.setPassword(DigestUtil.sha256Hex(userDTO.getPassword())); // 设置密码
            user.setPhoneNumber(AESUtil.encryptHex(userDTO.getPhoneNumber())); // 设置手机号
            user.setIdentity(userDTO.getIdentity()); // 设置身份
        }
        // 编辑用户
        user.setId(userDTO.getUserId());
        user.setNickName(userDTO.getNickName()); // 修改用户昵称
        user.setStatus(userDTO.getStatus()); // 修改用户状态
        user.setRemark(userDTO.getRemark()); // 修改用户备注
        userMapper.insertOrUpdate(user); // 插入或更新用户

        // 踢人
        if (null != userDTO.getUserId() && CommonConstants.USER_STATUS_DISABLE.equalsIgnoreCase(userDTO.getStatus())) {
            tokenService.delUser(userDTO.getUserId(), CommonConstants.USER_FROM_SYS);
        }

        return user.getId();
    }

    /**
     * 获取用户列表
     * @param userListReqDTO
     * @return
     */
    @Override
    public List<UserDTO> getUserList(UserListReqDTO userListReqDTO) {
        User userEntity = new User();
        userEntity.setId(userListReqDTO.getUserId());
        userEntity.setPhoneNumber(AESUtil.encryptHex(userListReqDTO.getPhoneNumber()));
        userEntity.setStatus(userListReqDTO.getStatus());

        List<User> list = userMapper.selectUserList(userEntity);
        List<UserDTO> userDTOList = new ArrayList<>();

        for (User user : list) {
            UserDTO userDTO = new UserDTO();
            BeanCopyUtil.copyProperties(user, userDTO);
            userDTO.setUserId(user.getId());
            userDTO.setPhoneNumber(AESUtil.decryptStr(user.getPhoneNumber()));
            userDTOList.add(userDTO);
        }
        return userDTOList;
    }

    /**
     * 获取当前登录用户
     * @return
     */
    @Override
    public UserLoginDTO getLoginUser() {
        LoginUserDTO loginUser = tokenService.getLoginUser();
        if (null == loginUser && loginUser.getUserId() == null) {
            throw new ServiceException("用户token有误！", ResultCode.INVALID_PARA.getCode());
        }

        User user = userMapper.selectById(loginUser.getUserId());
        if (null == user) {
            throw new ServiceException("用户不存在！", ResultCode.INVALID_PARA.getCode());
        }

        UserLoginDTO userLoginDTO = new UserLoginDTO();
        BeanCopyUtil.copyProperties(loginUser, userLoginDTO);
        BeanCopyUtil.copyProperties(user, userLoginDTO);

        return userLoginDTO;
    }
}
