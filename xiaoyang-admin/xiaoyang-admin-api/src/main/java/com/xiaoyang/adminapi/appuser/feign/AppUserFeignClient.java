package com.xiaoyang.adminapi.appuser.feign;

import com.xiaoyang.adminapi.appuser.domain.dto.UserEditReqDTO;
import com.xiaoyang.adminapi.appuser.domain.vo.AppUserVO;
import com.xiaoyang.commondomain.domain.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * C端用户远程调用
 */
@FeignClient(contextId = "appUserFeignClient", value = "xiaoyang-admin", path = "/app_user")
public interface AppUserFeignClient {

    /**
     * 根据openId注册用户
     * @param openId
     * @return
     */
    @GetMapping("/register/openid")
    R<AppUserVO> registerByOpenId(@RequestParam String openId);

    /**
     * 根据openId查询用户
     * @param openId
     * @return
     */
    @GetMapping("/open_id_find")
    R<AppUserVO> findByOpenId(@RequestParam String openId);

    /**
     * 编辑用户
     * @param userEditReqDTO
     * @return
     */
    @PutMapping("/edit")
    R<Void> edit(@RequestBody @Validated UserEditReqDTO userEditReqDTO);
}
