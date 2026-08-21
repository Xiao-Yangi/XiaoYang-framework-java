package com.xiaoyang.adminservice.map.controller;

import com.xiaoyang.adminapi.map.domain.vo.RegionVO;
import com.xiaoyang.adminapi.map.feign.MapFeignClient;
import com.xiaoyang.adminservice.map.domain.dto.RegionDTO;
import com.xiaoyang.adminservice.map.service.IMapService;
import com.xiaoyang.commoncore.utils.BeanCopyUtil;
import com.xiaoyang.commondomain.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
public class MapController implements MapFeignClient {

    @Autowired
    private IMapService mapService;

    /**
     * 获取区域列表
     * url: /admin/map/city_list
     * @return
     */
    @Override
    public R<List<RegionVO>> getRegionList() {
        List<RegionDTO> reginList = mapService.getReginList();
        List<RegionVO> regionVOList = BeanCopyUtil.copyListProperties(reginList, RegionVO::new);
        return R.ok(regionVOList);
    }
}
