package com.xiaoyang.adminapi.config.feign;

import com.xiaoyang.adminapi.config.domain.dto.DictionaryDataDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(contextId = "dictionaryFeignClient", value = "xiaoyang-admin")
public interface DictionaryFeignClient {

    /**
     * 根据类型获取字典数据列表
     * @param typeKey
     * @return
     */
    @GetMapping("/dictionary_data/type")
    List<DictionaryDataDTO> selectDictDataByType(@RequestParam String typeKey);
}
