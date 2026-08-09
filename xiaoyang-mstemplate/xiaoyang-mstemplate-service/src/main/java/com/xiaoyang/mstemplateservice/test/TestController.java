package com.xiaoyang.mstemplateservice.test;

import com.xiaoyang.commondomain.domain.R;
import com.xiaoyang.commondomain.domain.ResultCode;
import com.xiaoyang.commondomain.exception.ServiceException;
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

    @GetMapping("/exception")
    public R<Void> exception(int id) {
        if (id < 0) {
            throw new ServiceException(ResultCode.INVALID_CODE);
        } else if (id == 0) {
            throw new ServiceException("id不能等于0");
        } else if (id == 1) {
            throw new ServiceException(ResultCode.SEND_MSG_OVERLIMIT.getCode(), "id不能等于1");
        }

        return R.ok();
    }
}
