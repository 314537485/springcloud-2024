package com.pgf.controller;

import com.pgf.vo.RestResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * nacos配置中心测试
 *
 * @author pangf
 * @date 2024-11-18 15:15
 */
@RestController
@RequestMapping("/nacos")
@RefreshScope
public class ConfigNacosController {

    @Value("${nacos-demo.profile}")
    private String nacosDemoProfile;
    @Value("${nacos-demo.value}")
    private String value;

    /**
     * 测试配置中心是否正常
     *
     * @return RestResponse
     */
    @GetMapping("/demo")
    public RestResponse<String> detail(){
        String str = "当前环境为:"+ nacosDemoProfile + "，当前value:"+value;
        return RestResponse.success(str);
    }
}