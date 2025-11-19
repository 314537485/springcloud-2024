package com.pgf;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.context.config.annotation.RefreshScope;

/**
 * 支付模块提供者8001
 *
 * @author pangf
 * @date 2024-06-11 18:15
 */
@SpringBootApplication
@MapperScan("com.pgf.mapper")
@EnableDiscoveryClient
public class Payment8001 {
    public static void main(String[] args) {
        SpringApplication.run(Payment8001.class, args);
        System.out.println("Payment8001...启动成功!");
    }
}