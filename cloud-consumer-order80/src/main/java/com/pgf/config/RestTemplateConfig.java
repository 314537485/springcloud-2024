package com.pgf.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * RestTemplate配置类
 *
 * @author pangf
 * @date 2024-11-07 15:07
 */
@Configuration
public class RestTemplateConfig {

    /**
     * 通过微服务方式调用[http://cloud-payment-service]，需要加上@LoadBalanced注解，
     * 否则报错：Caused by: java.net.UnknownHostException: cloud-payment-service
     */
    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setReadTimeout(10000);
        factory.setConnectTimeout(10000);
        return new RestTemplate(factory);
    }
}