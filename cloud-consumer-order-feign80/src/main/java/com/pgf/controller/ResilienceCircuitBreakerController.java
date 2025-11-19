package com.pgf.controller;

import cn.hutool.json.JSONUtil;
import com.pgf.api.Resilience4jFeignApi;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Resilience4j-CircuitBreaker示例
 *
 * @author pangf
 * @date 2025-02-19 14:44
 */
@Slf4j
@RestController
@RequestMapping("/feign/resilience")
public class ResilienceCircuitBreakerController {
    @Resource
    private Resilience4jFeignApi resilience4jFeignApi;
    @Resource
    private CircuitBreakerRegistry circuitBreakerRegistry;

    /**
     * CircuitBreaker示例
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/circuitBreaker")
    @CircuitBreaker(name = "circuitBreakerDemo", fallbackMethod = "circuitBreakerFallback")
    public RestResponse<PayVO> circuitBreakerDemo(@RequestParam("id") Integer id){
        io.github.resilience4j.circuitbreaker.CircuitBreaker breaker1 = circuitBreakerRegistry.circuitBreaker("circuitBreakerDemo");
        io.github.resilience4j.circuitbreaker.CircuitBreaker.Metrics metrics = breaker1.getMetrics();
        CircuitBreakerConfig circuitBreakerConfig = breaker1.getCircuitBreakerConfig();
        log.info("请求进来-调用方法：" + "断路器状态state=" + breaker1.getState() +
                ", metrics[ failureRate=" + metrics.getFailureRate() +
                ", bufferedCalls=" + metrics.getNumberOfBufferedCalls() +
                ", failedCalls=" + metrics.getNumberOfFailedCalls() +
                ", successCalls=" + metrics.getNumberOfSuccessfulCalls() +
                ", notPermittedCalls=" + metrics.getNumberOfNotPermittedCalls() +
                " ]"
        );
        // 演示抛出java.lang.ArithmeticException异常，模拟熔断，由于yml中配置了ignore-exceptions所以不会被标记为异常调用
//        doError();
        RestResponse<PayVO> detail = resilience4jFeignApi.circuitBreaker(id);
        return detail;
    }



    /**
     * 模拟超时情况
     */
    public String doTimeOut() {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        try {
            Thread.sleep(1000 * 5L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        stopWatch.stop();
        log.info("异步任务耗时:" + stopWatch.getTotalTimeMillis());
        return "ok";
    }

    /**
     * 模拟异常情况
     */
    private void doError() {
        int a = 0;
        System.out.println(1/a);
    }

    /**
     * 断路器开启时的fallback方法
     *
     * @param id 接口调用参数
     * @param ex 异常类型：断路器开启时抛CallNotPermittedException异常，可以自己扩大异常范围，这样其他异常也可以拦截
     */
    public RestResponse<String> circuitBreakerFallback(Integer id, CallNotPermittedException ex) {
        // 获取断路器 name和@CircuitBreaker(name="circuitBreakerDemo")保持一致
        io.github.resilience4j.circuitbreaker.CircuitBreaker breaker1 = circuitBreakerRegistry.circuitBreaker("circuitBreakerDemo");
        io.github.resilience4j.circuitbreaker.CircuitBreaker.Metrics metrics = breaker1.getMetrics();
        CircuitBreakerConfig circuitBreakerConfig = breaker1.getCircuitBreakerConfig();
        log.info("circuitBreakerConfig配置信息:{}", JSONUtil.toJsonStr(circuitBreakerConfig));

        log.info("方法降级中：" + "短路器状态state=" + breaker1.getState() +
                ", metrics[ failureRate=" + metrics.getFailureRate() +
                ", bufferedCalls=" + metrics.getNumberOfBufferedCalls() +
                ", failedCalls=" + metrics.getNumberOfFailedCalls() +
                ", successCalls=" + metrics.getNumberOfSuccessfulCalls() +
                ", notPermittedCalls=" + metrics.getNumberOfNotPermittedCalls() +
                " ]"
        );
        log.info("方法降级中：circuitBreaker开启熔断，调用resilience-circuitBreaker的fallback方法了");
        // 熔断开启后，会抛出CallNotPermittedException异常，导致即使服务接口正常，也无法正确返回结果，给出友好提示
        String errorMsg = "resilience-circuitBreaker开启熔断，id="+id+"-[未查到结果]-服务降级了";
        return RestResponse.success(errorMsg);
    }
}