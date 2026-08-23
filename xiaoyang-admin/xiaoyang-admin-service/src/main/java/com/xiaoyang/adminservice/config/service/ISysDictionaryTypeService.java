package com.xiaoyang.adminservice.config.service;

import com.xiaoyang.adminapi.config.domain.dto.DictionaryTypeWriteReqDTO;

/**
 * 字典类型表 服务类
 * @author xiaoyang
 * @since 2026-08-23
 */
public interface ISysDictionaryTypeService {

    /**
     * 添加字典类型
     * @param dictionaryTypeWriteReqDTO 字典类型
     * @return Long
     */
    Long addType(DictionaryTypeWriteReqDTO dictionaryTypeWriteReqDTO);
}
