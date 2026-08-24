package com.xiaoyang.adminservice.config.controller;

import com.xiaoyang.adminapi.config.domain.dto.DictionaryDataAddReqDTO;
import com.xiaoyang.adminapi.config.domain.dto.DictionaryDataListReqDTO;
import com.xiaoyang.adminapi.config.domain.dto.DictionaryTypeListReqDTO;
import com.xiaoyang.adminapi.config.domain.dto.DictionaryTypeWriteReqDTO;
import com.xiaoyang.adminapi.config.domain.vo.DictionaryDataVO;
import com.xiaoyang.adminapi.config.domain.vo.DictionaryTypeVO;
import com.xiaoyang.adminservice.config.service.ISysDictionaryTypeService;
import com.xiaoyang.commondomain.domain.R;
import com.xiaoyang.commondomain.domain.vo.BasePageVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 字典服务相关接口
 * @author xiaoyang
 * @since 2026-08-23
 */
@Slf4j
@RestController
public class SysDictionaryTypeController {

    @Autowired
    private ISysDictionaryTypeService sysDictionaryTypeService;

    /**
     * 新增字典类型
     * @param dictionaryTypeWriteReqDTO
     * @return
     */
    @PostMapping("/dictionary_type/add")
    public R<Long> addType(@RequestBody @Validated DictionaryTypeWriteReqDTO dictionaryTypeWriteReqDTO) {
        log.info("请求参数{}", dictionaryTypeWriteReqDTO);
        return R.ok(sysDictionaryTypeService.addType(dictionaryTypeWriteReqDTO));
    }

    /**
     * 查询字典类型列表
     * @param dictionaryTypeListReqDTO
     * @return
     */
    @GetMapping("/dictionary_type/list")
    public R<BasePageVO<DictionaryTypeVO>> listType(@Validated DictionaryTypeListReqDTO dictionaryTypeListReqDTO) {
        log.info("请求参数{}", dictionaryTypeListReqDTO);
        return R.ok(sysDictionaryTypeService.getTypeList(dictionaryTypeListReqDTO));
    }

    /**
     * 编辑字典类型
     * @param dictionaryTypeWriteReqDTO
     * @return
     */
    @PostMapping("/dictionary_type/edit")
    public R<Long> editType(@RequestBody @Validated DictionaryTypeWriteReqDTO dictionaryTypeWriteReqDTO) {
        log.info("请求参数{}", dictionaryTypeWriteReqDTO);
        return R.ok(sysDictionaryTypeService.editType(dictionaryTypeWriteReqDTO));
    }

    /**
     * 新增字典数据
     * @param dictionaryDataAddReqDTO
     * @return
     */
    @PostMapping("/dictionary_data/add")
    public R<Long> addData(@RequestBody @Validated DictionaryDataAddReqDTO dictionaryDataAddReqDTO) {
        log.info("请求参数{}", dictionaryDataAddReqDTO);
        return R.ok(sysDictionaryTypeService.addData(dictionaryDataAddReqDTO));
    }

    /**
     * 查询字典数据列表
     * @param dictionaryDataListReqDTO
     * @return
     */
    @GetMapping("/dictionary_data/list")
    public R<BasePageVO<DictionaryDataVO>> listData(DictionaryDataListReqDTO dictionaryDataListReqDTO) {
        log.info("请求参数{}", dictionaryDataListReqDTO);
        return R.ok(sysDictionaryTypeService.getDataList(dictionaryDataListReqDTO));
    }
}
