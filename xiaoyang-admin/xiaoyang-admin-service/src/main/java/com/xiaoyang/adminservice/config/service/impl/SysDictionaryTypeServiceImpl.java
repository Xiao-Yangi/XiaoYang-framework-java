package com.xiaoyang.adminservice.config.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xiaoyang.adminapi.config.domain.dto.DictionaryTypeWriteReqDTO;
import com.xiaoyang.adminservice.config.domain.entity.SysDictionaryType;
import com.xiaoyang.adminservice.config.mapper.SysDictionaryTypeMapper;
import com.xiaoyang.adminservice.config.service.ISysDictionaryTypeService;
import com.xiaoyang.commondomain.exception.ServiceException;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 字典类型表 服务实现类
 * @author xiaoyang
 * @since 2026-08-23
 */
@Service
public class SysDictionaryTypeServiceImpl implements ISysDictionaryTypeService {

    @Autowired
    private SysDictionaryTypeMapper sysDictionaryTypeMapper;

    /**
     * 添加字典类型
     * @param dictionaryTypeWriteReqDTO 字典类型
     * @return
     */
    @Override
    public Long addType(DictionaryTypeWriteReqDTO dictionaryTypeWriteReqDTO) {
        LambdaQueryWrapper<SysDictionaryType> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        // select id from sys_dictionary_type where type_key = #{typeKey} or type_key = #{typeKey}
        lambdaQueryWrapper.select(SysDictionaryType::getId).eq(SysDictionaryType::getTypeKey, dictionaryTypeWriteReqDTO.getTypeKey()).or()
                .eq(SysDictionaryType::getTypeKey, dictionaryTypeWriteReqDTO.getTypeKey());
        SysDictionaryType sysDictionaryType = sysDictionaryTypeMapper.selectOne(lambdaQueryWrapper);
        if (sysDictionaryType != null) {
            throw new ServiceException("字典类型已存在");
        }

        // 不存在, 添加数据
        sysDictionaryType = new SysDictionaryType();
        sysDictionaryType.setTypeKey(dictionaryTypeWriteReqDTO.getTypeKey());
        sysDictionaryType.setValue(dictionaryTypeWriteReqDTO.getValue());
        if (StringUtils.isNotBlank(dictionaryTypeWriteReqDTO.getRemark())) {
            // 判断备注是否为空，不为空则赋值
            sysDictionaryType.setRemark(dictionaryTypeWriteReqDTO.getRemark());
        }

        sysDictionaryTypeMapper.insert(sysDictionaryType);

        return sysDictionaryType.getId();
    }
}
