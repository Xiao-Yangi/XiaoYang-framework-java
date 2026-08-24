package com.xiaoyang.adminservice.config.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiaoyang.adminapi.config.domain.dto.ArgumentAddReqDTO;
import com.xiaoyang.adminservice.config.domain.entity.SysArgument;
import com.xiaoyang.adminservice.config.mapper.SysArgumentMapper;
import com.xiaoyang.adminservice.config.service.ISysArgumentService;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commondomain.domain.ResultCode;
import com.xiaoyang.commondomain.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 系统参数表 服务实现类
 * @author xiaoyang
 * @since 2026-08-24
 */
@Slf4j
@Service
public class SysArgumentServiceImpl implements ISysArgumentService {

    @Autowired
    private SysArgumentMapper sysArgumentMapper;

    /**
     * 添加参数
     * @param argumentAddReqDTO
     * @return
     */
    @Override
    public Long add(ArgumentAddReqDTO argumentAddReqDTO) {
        SysArgument sysArgument = sysArgumentMapper.selectOne(new LambdaQueryWrapper<SysArgument>()
                .eq(SysArgument::getConfigKey, argumentAddReqDTO.getConfigKey())
                .or()
                .eq(SysArgument::getName, argumentAddReqDTO.getName()));
        if (sysArgument != null) {
            // 参数已存在
            throw new ServiceException(ResultCode.ERROR.getCode(), "参数已存在");
        }

        sysArgument = new SysArgument();
        BeanCopyUtil.copyProperties(argumentAddReqDTO, sysArgument);
        log.info("sysArgument：{}", sysArgument);
        sysArgumentMapper.insert(sysArgument);

        return sysArgument.getId();
    }
}
