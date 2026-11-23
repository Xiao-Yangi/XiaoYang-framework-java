package com.xiaoyang.portalservice.user.domain.dto.request;

import com.xiaoyang.portalservice.user.domain.dto.LoginDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class WechatLoginReqDTO extends LoginDTO {

    /**
     * 微信openID
     */
    @NotBlank(message = "openID不能为空！")
    private String openId;
}
