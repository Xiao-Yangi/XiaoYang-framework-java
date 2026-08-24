package com.xiaoyang.adminservice.config.service;

import com.xiaoyang.adminapi.config.domain.dto.DictionaryDataAddReqDTO;
import com.xiaoyang.adminapi.config.domain.dto.DictionaryDataListReqDTO;
import com.xiaoyang.adminapi.config.domain.dto.DictionaryTypeListReqDTO;
import com.xiaoyang.adminapi.config.domain.dto.DictionaryTypeWriteReqDTO;
import com.xiaoyang.adminapi.config.domain.vo.DictionaryDataVO;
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

    /**
     * 编辑字典类型
     * @param dictionaryTypeWriteReqDTO
     * @return
     */
    Long editType(DictionaryTypeWriteReqDTO dictionaryTypeWriteReqDTO);

    /**
     * 添加字典数据
     * @param dictionaryDataAddReqDTO
     * @return
     */
    Long addData(DictionaryDataAddReqDTO dictionaryDataAddReqDTO);

    /**
     * 获取字典数据列表
     * @param dictionaryDataListReqDTO
     * @return
     */
    BasePageVO<DictionaryDataVO> getDataList(DictionaryDataListReqDTO dictionaryDataListReqDTO);
}
