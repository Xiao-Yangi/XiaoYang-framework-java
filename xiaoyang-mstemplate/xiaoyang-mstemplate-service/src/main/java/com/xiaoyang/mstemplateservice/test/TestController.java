package com.xiaoyang.mstemplateservice.test;

import com.xiaoyang.commondomain.domain.R;
import com.xiaoyang.commondomain.domain.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/test")
public class TestController {

    @GetMapping("/info")
    public void info() {
        log.info("接口调用测试");
    }

    @GetMapping("/result")
    public R<User> result(int id) {
        if (id < 0) {
            return R.fail(ResultCode.ERROR.getMsg());
        }
        User user = new User();
        user.setName("xiaoyang");
        return R.ok(user);
    }
}
