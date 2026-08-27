package com.xiaoyang.mstemplateservice.test;

import com.xiaoyang.commondomain.domain.R;
import com.xiaoyang.commondomain.domain.ResultCode;
import com.xiaoyang.commondomain.exception.ServiceException;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Date;

@Slf4j
@Validated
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
            throw new ServiceException("id不能等于1", ResultCode.SEND_MSG_OVERLIMIT.getCode());
        }

        return R.ok();
    }

    @PostMapping("/validated/a1")
    public R<ValidationUserDTO> a1(@RequestBody @Validated ValidationUserDTO userDto) {
        System.out.println(userDto);
        userDto.setEndDate(LocalDate.now());
        userDto.setDate(new Date());
        return R.ok(userDto);
    }

    @GetMapping("/validated/a2")
    public int a2(@Validated ValidationUserDTO userDto) {
        System.out.println(userDto);
        return 0;
    }

    @GetMapping("/validated/a3")
    public int a3(@Min(value = 0, message = "id不能⼩于0") int id,
                  @NotBlank(message = "姓名不能为空") String name) {
        System.out.println(id);
        System.out.println(name);
        return 0;
    }

    @GetMapping("/validated/a4/{id}/{name}")
    public int a4(@Min(value = 0, message = "id不能⼩于0")@PathVariable("id") int id,
                  @NotBlank(message = "姓名不能为空") @PathVariable("name") String name) {
        return 0;
    }
}
