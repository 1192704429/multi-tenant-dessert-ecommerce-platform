package com.dessert.mall;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * @author wuming
 * @description: 多租户的甜品商城服务端启动入口
 */
@SpringBootApplication
@Slf4j
@MapperScan("com.dessert.mall.**.mapper")
@EnableScheduling
public class MultiTenantDessertMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiTenantDessertMallApplication.class, args);
        log.info("JAVA后端服务启动成功！！！！！！");
    }

}
