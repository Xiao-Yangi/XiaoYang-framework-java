package com.xiaoyang.yskgateway;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@Slf4j
@SpringBootApplication
public class YskGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(YskGatewayApplication.class, args);
        log.info("网关服务启动成功!");
    }
}
