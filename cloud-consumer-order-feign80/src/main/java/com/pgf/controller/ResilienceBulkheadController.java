package com.pgf.controller;

import cn.hutool.core.date.DateUtil;
import com.pgf.api.PaymentFeignApi;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import io.github.resilience4j.bulkhead.BulkheadFullException;
import io.github.resilience4j.bulkhead.BulkheadRegistry;
import io.github.resilience4j.bulkhead.ThreadPoolBulkhead;
import io.github.resilience4j.bulkhead.ThreadPoolBulkheadRegistry;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.CompletableFuture;

/**
 * Resilience4j-Bulkhead示例
 *
 * @author pangf
 * @date 2025-03-14 15:38
 */
@Slf4j
@RestController
@RequestMapping("/feign/resilience")
public class ResilienceBulkheadController {

    @Resource
    private BulkheadRegistry bulkheadRegistry;
    @Resource
    private ThreadPoolBulkheadRegistry threadPoolBulkheadRegistry;
    @Resource
    private PaymentFeignApi paymentFeignApi;

    /**
     * bulkhead示例1
     * 使用application-Bulkhead.yml文件中的default配置，最大并发线程数为3，当并发数量超过3会走fallback
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/bulkhead1")
    @Bulkhead(name = "bulkheadDemo1", type = Bulkhead.Type.SEMAPHORE, fallbackMethod = "bulkheadFallback")
    public RestResponse<PayVO> bulkheadDemo1(@RequestParam("id") Integer id){
        io.github.resilience4j.bulkhead.Bulkhead.Metrics metrics = bulkheadRegistry.bulkhead("bulkheadDemo1").getMetrics();
        log.info("请求进来-调用方法：当前时间可以用的线程数={}，允许最大的线程数={}", metrics.getAvailableConcurrentCalls(), metrics.getMaxAllowedConcurrentCalls());

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("请求进来-开始调用，开始时间：{}", DateUtil.now());
        doError();
//        doTimeOut();
        RestResponse<PayVO> detail = paymentFeignApi.detail(id);
        stopWatch.stop();
        log.info("请求进来-完成调用，结束时间：{}", DateUtil.now());
        return detail;
    }

    /**
     * bulkhead示例2
     * 使用application-Bulkhead.yml文件中的bulkheadDemo2配置，最大并发线程数为2，当并发数量超过3会走fallback
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/bulkhead2")
    @Bulkhead(name = "bulkheadDemo2", type = Bulkhead.Type.SEMAPHORE, fallbackMethod = "bulkheadFallback")
    public RestResponse<PayVO> bulkheadDemo(@RequestParam("id") Integer id){
        io.github.resilience4j.bulkhead.Bulkhead.Metrics metrics = bulkheadRegistry.bulkhead("bulkheadDemo2").getMetrics();
        log.info("请求进来-调用方法：当前时间可以用的线程数={}，允许最大的线程数={}", metrics.getAvailableConcurrentCalls(), metrics.getMaxAllowedConcurrentCalls());

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("请求进来-开始调用，开始时间：{}", DateUtil.now());
        doTimeOut();
        RestResponse<PayVO> detail = paymentFeignApi.detail(id);
        stopWatch.stop();
        log.info("请求进来-完成调用，结束时间：{}", DateUtil.now());
        return detail;
    }

    /**
     * bulkhead示例3
     * 使用application-Bulkhead.yml文件中的bulkheadDemo2配置，最大并发线程数为3=（最大线程数2+队列容量1），当并发数量超过3会走fallback
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/bulkhead3")
    @Bulkhead(name = "bulkheadDemo3", type = Bulkhead.Type.THREADPOOL, fallbackMethod = "bulkheadFallback3")
    public CompletableFuture<RestResponse<PayVO>> bulkheadDemo3(@RequestParam("id") Integer id){
        ThreadPoolBulkhead.Metrics metrics = threadPoolBulkheadRegistry.bulkhead("bulkheadDemo3").getMetrics();
        log.info("请求进来-调用方法：允许的最大线程数={}，核心线程数={},队列容量={},线程池中当前线程数={},活动线程数={},可用线程数={},队列深度={}",
                metrics.getMaximumThreadPoolSize(), metrics.getCoreThreadPoolSize(), metrics.getQueueCapacity(), metrics.getThreadPoolSize(),
                metrics.getActiveThreadCount(),metrics.getAvailableThreadCount(),metrics.getQueueDepth());

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("请求进来-开始调用，开始时间：{}", DateUtil.now());
        CompletableFuture<RestResponse<PayVO>> completableFuture = null;
        completableFuture = CompletableFuture.supplyAsync(() -> {
            doTimeOut();
            return paymentFeignApi.detail(id);
        });
//        RestResponse<PayVO> detail = paymentFeignApi.detail(id);
        stopWatch.stop();
        log.info("请求进来-完成调用，结束时间：{}", DateUtil.now());
        return completableFuture;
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
     * bulkhead的fallback方法
     * 如果这里的ex参数类型是 BulkheadFullException，则只会拦截该异常，其他异常不会拦截，其他异常会被自定义的异常拦截BaseGlobalExceptionHandler.java统一拦截处理
     *
     * @param id 接口调用参数
     * @param ex 异常类型：超过并发数量会抛io.github.resilience4j.bulkhead.BulkheadFullException异常，可以自己扩大异常范围，这样其他异常也可以拦截
     */
    public RestResponse<String> bulkheadFallback(Integer id, BulkheadFullException ex) {
        log.error("方法降级中：bulkhead开启熔断，调用resilience-bulkhead的fallback方法了,异常信息：",ex);
        // 熔断开启后，会抛出BulkheadFullException异常，导致即使服务接口正常，也无法正确返回结果，给出友好提示
        String errorMsg = "根据id="+id+"，查询接口超过设置并发量，bulkhead开启熔断，走到了fallback方法，可以给出友好提示信息";

        return RestResponse.success(errorMsg);
    }
    /**
     * bulkhead的fallback方法
     * 如果这里的ex参数类型是 BulkheadFullException，则只会拦截超时异常，其他异常不会拦截，会被自定义的异常拦截BaseGlobalExceptionHandler.java统一拦截处理
     *
     * @param id 接口调用参数
     * @param ex 异常类型：超时会抛io.github.resilience4j.bulkhead.BulkheadFullException异常，可以自己扩大异常范围，这样其他异常也可以拦截
     */
    public CompletableFuture<RestResponse<PayVO>> bulkheadFallback3(Integer id, Exception ex) {
        log.error("方法降级中：bulkhead开启熔断，调用resilience-bulkhead的fallback方法了,异常信息：",ex);
        // 熔断开启后，会抛出CallNotPermittedException异常，导致即使服务接口正常，也无法正确返回结果，给出友好提示
        String errorMsg = "根据id="+id+"，查询接口超过设置并发量，timeLimiter开启熔断，走到了fallback方法，可以给出友好提示信息";

        CompletableFuture<RestResponse<PayVO>> completableFuture = CompletableFuture.completedFuture(
                RestResponse.fail(errorMsg));
        return completableFuture;
    }
}