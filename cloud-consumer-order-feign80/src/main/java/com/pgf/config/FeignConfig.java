package com.pgf.config;

import feign.Logger;
import feign.Retryer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * feign配置类
 *
 * @author pangf
 * @date 2024-11-26 14:15
 */
@Configuration
public class FeignConfig {

    /**
     * 重试机制-默认是关闭的，需要自己开启
     */
    @Bean
    public Retryer retryer() {
        // 默认不重试
//        return Retryer.NEVER_RETRY;

        // 第一个参数：初始化等待时间，单位毫秒；第二个参数：最大等待时间，单位毫秒；第三个参数：最大重试次数3
        // 表示最多请求3次，每次请求间隔100毫秒，超过5秒还没响应，则不再重试
        return new Retryer.Default(100, 5000, 3);
    }

    /**
     * feign日志级别
     */
    @Bean
    public Logger.Level feignLoggerLevel() {
        // 默认为NONE，不打印日志
//        return Logger.Level.NONE;
        // 请求日志级别
        return Logger.Level.FULL;
    }
}