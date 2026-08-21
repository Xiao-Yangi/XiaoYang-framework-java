package com.xiaoyang.adminservice.map.service.impl;

import com.xiaoyang.adminapi.map.constants.MapConstants;
import com.xiaoyang.adminservice.map.domain.dto.RegionDTO;
import com.xiaoyang.adminservice.map.domain.entity.SysRegion;
import com.xiaoyang.adminservice.map.mapper.RegionMapper;
import com.xiaoyang.adminservice.map.service.IMapService;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MapServiceImpl implements IMapService {

    @Autowired
    private RegionMapper regionMapper;

    /**
     * 获取区域列表
     * 步骤:
     * 1. 声明空列表
     * 2. 查询数据库
     * 3. 提取城市数据列表, 并转换对象返回
     * @return
     */
    @Override
    public List<RegionDTO> getReginList() {
        List<RegionDTO> result = new ArrayList<>();
        List<SysRegion> list = regionMapper.selectAllRegion();
        for (SysRegion sysRegion : list) {
            if (sysRegion.getLevel().equals(MapConstants.CITY_LEVEL)) {
                RegionDTO regionDTO = new RegionDTO();
                // 实体转 dto
                BeanCopyUtil.copyProperties(sysRegion, regionDTO);
                result.add(regionDTO);
            }
        }
        return result;
    }
}
