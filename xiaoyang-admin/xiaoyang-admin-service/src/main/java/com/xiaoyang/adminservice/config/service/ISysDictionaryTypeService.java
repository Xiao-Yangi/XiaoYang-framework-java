package com.xiaoyang.adminservice.config.service;

import com.xiaoyang.adminapi.config.domain.dto.DictionaryTypeListReqDTO;
import com.xiaoyang.adminapi.config.domain.dto.DictionaryTypeWriteReqDTO;
import com.xiaoyang.adminapi.config.domain.vo.DictionaryTypeVO;
import com.xiaoyang.commondomain.domain.vo.BasePageVO;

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

    /**
     * 获取字典类型列表
     * @param dictionaryTypeListReqDTO
     * @return
     */
    BasePageVO<DictionaryTypeVO> getTypeList(DictionaryTypeListReqDTO dictionaryTypeListReqDTO);

    Long editType(DictionaryTypeWriteReqDTO dictionaryTypeWriteReqDTO);
}
