package com.xiaoyang.adminservice.config.controller;


import com.xiaoyang.adminapi.config.domain.dto.ArgumentAddReqDTO;
import com.xiaoyang.adminservice.config.service.ISysArgumentService;
import com.xiaoyang.commondomain.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统参数相关接口
 * @author xiaoyang
 * @since 2026-08-24
 */
@Slf4j
@RestController
@RequestMapping("/argument")
public class SysArgumentController {

    @Autowired
    private ISysArgumentService sysArgumentService;

    /**
     * 添加参数
     * @param argumentAddReqDTO
     * @return
     */
    @PostMapping("/add")
    public R<Long> add(@RequestBody ArgumentAddReqDTO argumentAddReqDTO) {
        log.info("请求参数{}", argumentAddReqDTO);
        return R.ok(sysArgumentService.add(argumentAddReqDTO));
    }
}
