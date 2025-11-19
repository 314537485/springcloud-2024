package com.pgf.controller;

import cn.hutool.core.date.DateUtil;
import com.pgf.api.Resilience4jFeignApi;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeoutException;

/**
 * Resilience4j-TimeLimiter示例
 *
 * @author pangf
 * @date 2025-02-19 14:44
 */
@Slf4j
@RestController
@RequestMapping("/feign/resilience")
public class ResilienceTimeLimiterController {
    @Resource
    private Resilience4jFeignApi resilience4jFeignApi;

    /**
     * TimeLimiter示例1
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/timeLimiter1")
    @TimeLimiter(name = "timeLimiterDemo", fallbackMethod = "timeLimiterFallback")
    public CompletableFuture<RestResponse<PayVO>> timeLimiter1(@RequestParam("id") Integer id){
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("请求进来-开始调用，开始时间：{}", DateUtil.now());
        CompletableFuture<RestResponse<PayVO>> completableFuture = null;
        completableFuture = CompletableFuture.supplyAsync(() -> {
            return doTimeOut(id);
        });
        stopWatch.stop();
        log.info("请求进来-完成调用，结束时间：{}", DateUtil.now());
        log.info("主线程方法耗时(ms):" + stopWatch.getTotalTimeMillis());
        return completableFuture;
    }

    /**
     * TimeLimiter示例2
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/timeLimiter2")
    @TimeLimiter(name = "timeLimiterDemo", fallbackMethod = "timeLimiterFallback")
    public CompletableFuture<RestResponse<PayVO>> timeLimiter2(@RequestParam("id") Integer id){
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("请求进来-开始调用，开始时间：{}", DateUtil.now());
        CompletableFuture<RestResponse<PayVO>> completableFuture = null;
        completableFuture = CompletableFuture.supplyAsync(() -> {
//            return resilience4jFeignApi.timeLimiter(id);
            // 如果抛出异常，且fallback方法中的异常可以拦截，则走fallback方法，否则走全局自定义的异常拦截BaseGlobalExceptionHandler.java统一拦截处理
//            doError();
            return doTimeOut(id);
        });
        stopWatch.stop();
        log.info("请求进来-完成调用，结束时间：{}", DateUtil.now());
        log.info("主线程方法耗时(ms):" + stopWatch.getTotalTimeMillis());
        return completableFuture;
    }

    /**
     * 模拟超时情况
     */
    public RestResponse<PayVO> doTimeOut(Integer id) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("异步任务-开始调用，开始时间：{}", DateUtil.now());
        try {
            Thread.sleep(1000 * 10L);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        log.info("异步任务-结束调用，结束时间：{}", DateUtil.now());
        stopWatch.stop();
        RestResponse<PayVO> payVO = resilience4jFeignApi.circuitBreaker(id);
        log.info("异步任务-耗时(ms):" + stopWatch.getTotalTimeMillis());
        log.info("异步任务-返回结果:{}", payVO);

        return  payVO;
    }

    /**
     * timelimiter的fallback方法
     * 如果这里的ex参数类型是TimeoutException，则只会拦截超时异常，其他异常不会拦截，其他异常会被自定义的异常拦截BaseGlobalExceptionHandler.java统一拦截处理
     *
     * @param id 接口调用参数
     * @param ex 异常类型：超时会抛java.util.concurrent.TimeoutException异常，可以自己扩大异常范围，这样其他异常也可以拦截
     */
    public CompletableFuture<RestResponse<PayVO>> timeLimiterFallback(Integer id, TimeoutException ex) {
        log.error("方法降级中：timeLimiter开启熔断，调用resilience-timeLimiter的fallback方法了,异常信息：",ex);
        // 熔断开启后，会抛出TimeoutException异常，导致即使服务接口正常，也无法正确返回结果，给出友好提示
        String errorMsg = "根据id="+id+"，查询接口超时了，timeLimiter开启熔断，走到了fallback方法，可以给出友好提示信息";

        CompletableFuture<RestResponse<PayVO>> completableFuture = CompletableFuture.completedFuture(
                RestResponse.fail(errorMsg));
        return completableFuture;
    }

    /**
     * 模拟异常情况
     */
    private void doError() {
        int a = 0;
        System.out.println(1/a);
    }
}