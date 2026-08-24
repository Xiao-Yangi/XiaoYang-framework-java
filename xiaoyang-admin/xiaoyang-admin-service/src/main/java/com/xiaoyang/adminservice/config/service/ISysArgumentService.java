package com.xiaoyang.adminservice.config.service;

import com.xiaoyang.adminapi.config.domain.dto.ArgumentAddReqDTO;
import com.xiaoyang.adminservice.config.domain.entity.SysArgument;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 系统参数表 服务类
 * @author xiaoyang
 * @since 2026-08-24
 */
public interface ISysArgumentService {

    /**
     * 添加参数
     * @param argumentAddReqDTO
     * @return
     */
    Long add(ArgumentAddReqDTO argumentAddReqDTO);
}
