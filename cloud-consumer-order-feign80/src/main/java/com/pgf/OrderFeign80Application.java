package com.pgf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableDiscoveryClient	// 开启服务注册和发现
@EnableFeignClients		// 开启Feign调用
public class OrderFeign80Application {

	public static void main(String[] args) {
		SpringApplication.run(OrderFeign80Application.class, args);
		System.out.println("consumer-order-feign-80...启动成功!");
	}

}
