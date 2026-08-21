package com.xiaoyang.adminservice.map.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.xiaoyang.adminapi.map.constants.MapConstants;
import com.xiaoyang.adminservice.map.domain.dto.RegionDTO;
import com.xiaoyang.adminservice.map.domain.entity.SysRegion;
import com.xiaoyang.adminservice.map.mapper.RegionMapper;
import com.xiaoyang.adminservice.map.service.IMapService;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commonredis.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MapServiceImpl implements IMapService {

    @Autowired
    private RegionMapper regionMapper;

    @Autowired
    private RedisService redisService;


    /**
     * 获取区域列表V2版本
     * 步骤:
     * 1. 声明空列表
     * 2. 查询redis缓存 获取区域列表 如果有直接返回, 否则查询数据库
     * 3. 查询数据库
     * 4. 提取城市数据列表, 并转换对象返回
     * @return
     */
    @Override
    public List<RegionDTO> getReginList() {
        List<RegionDTO> result = new ArrayList<>();
        // 查询redis
        List<RegionDTO> cacheObject = redisService.getCacheObject(MapConstants.CACHE_MAP_CITY_KEY, new TypeReference<List<RegionDTO>>() {
        });
        if (cacheObject != null) {
            return cacheObject;
        }
        // redis中没有数据 查询数据库
        List<SysRegion> list = regionMapper.selectAllRegion();
        for (SysRegion sysRegion : list) {
            if (sysRegion.getLevel().equals(MapConstants.CITY_LEVEL)) {
                RegionDTO regionDTO = new RegionDTO();
                // 实体转 dto
                BeanCopyUtil.copyProperties(sysRegion, regionDTO);
                result.add(regionDTO);
            }
        }
        // 将数据存入redis
        redisService.setCacheObject(MapConstants.CACHE_MAP_CITY_KEY, result);
        return result;
    }

    /**
     * 获取区域列表V1版本
     * 步骤:
     * 1. 声明空列表
     * 2. 查询数据库
     * 3. 提取城市数据列表, 并转换对象返回
     * @return
     */
//    @Override
    public List<RegionDTO> getReginListV1() {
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
