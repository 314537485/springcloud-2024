package com.pgf;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient //服务注册和发现
public class CloudGateway8888Application {

	public static void main(String[] args) {
		SpringApplication.run(CloudGateway8888Application.class, args);
	}

}
