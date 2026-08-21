package com.xiaoyang.adminservice.map.service;

import com.xiaoyang.adminservice.map.domain.dto.RegionDTO;

import java.util.List;
import java.util.Map;

public interface IMapService {

    List<RegionDTO> getReginList();

    Map<String, List<RegionDTO>> getCityPyList();
}
