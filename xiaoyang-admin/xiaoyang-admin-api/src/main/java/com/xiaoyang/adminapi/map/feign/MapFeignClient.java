package com.xiaoyang.adminapi.map.feign;

import com.xiaoyang.adminapi.map.domain.vo.RegionVO;
import com.xiaoyang.commondomain.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

/**
 * 地图服务Feign客户端
 */
@FeignClient(contextId = "MapFeignClient", value = "xiaoyang-admin")
public interface MapFeignClient {

    /**
     * 获取区域列表
     * @return
     */
    @GetMapping("/map/city_list")
    R<List<RegionVO>> getRegionList();

    /**
     * 按照A-Z归类的城市列表信息
     * @return
     */
    @GetMapping("/map/city_pinyin_list")
    R<Map<String, List<RegionVO>>> getCityPyList();
}
