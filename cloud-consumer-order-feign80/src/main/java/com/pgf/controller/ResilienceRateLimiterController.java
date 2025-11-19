package com.pgf.controller;

import cn.hutool.core.date.DateUtil;
import com.pgf.api.PaymentFeignApi;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StopWatch;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Resilience4j-RateLimiter示例
 *
 * @author pangf
 * @date 2025-05-30 15:57
 */
@Slf4j
@RestController
@RequestMapping("/feign/resilience")
public class ResilienceRateLimiterController {
    @Resource
    private RateLimiterRegistry rateLimiterRegistry;
    @Resource
    private PaymentFeignApi paymentFeignApi;

    /**
     * rateLimiter示例1
     * 使用application-RateLimiter.yml文件中的default配置，最大并发线程数为3，当并发数量超过3会走fallback
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/rateLimiter1")
    @RateLimiter(name = "rateLimiterDemo", fallbackMethod = "rateLimiterFallback")
    public RestResponse<PayVO> rateLimiterDemo1(@RequestParam("id") Integer id) {
        // getAvailablePermissions()   表示当前时间窗口内，该限流器（RateLimiter）还允许多少个请求通过
        // getNumberOfWaitingThreads() 表示当前正在等待获取许可（令牌）的线程数量
        /*
         * 如果 limit-for-period=2，同时有 4 个并发请求到达，并且 timeout-duration > 0，前两个请求成功获取许可，第三个和第四个请求进入等待队列，此时 getNumberOfWaitingThreads() 返回 2。
         * 如果 timeout-duration=0，则超过限制的请求不会等待，而是直接失败，也不会增加该值
         */
        io.github.resilience4j.ratelimiter.RateLimiter.Metrics metrics = rateLimiterRegistry.rateLimiter("rateLimiterDemo").getMetrics();
        log.info("请求进来-调用方法：当前可用允许线程数={}，等待线程数={}", metrics.getAvailablePermissions(), metrics.getNumberOfWaitingThreads());

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        log.info("请求进来-开始调用，开始时间：{}", DateUtil.now());
//        doError();
        doTimeOut();
        RestResponse<PayVO> detail = paymentFeignApi.detail(id);
        stopWatch.stop();
        log.info("请求进来-完成调用，结束时间：{}，耗时：{}秒", DateUtil.now(), stopWatch.getTotalTimeSeconds());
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
     * rateLimiter的fallback方法
     * 如果这里的ex参数类型是 RequestNotPermitted，则只会拦截该异常，其他异常不会拦截，其他异常会被自定义的异常拦截BaseGlobalExceptionHandler.java统一拦截处理
     *
     * @param id 接口调用参数
     * @param ex 异常类型：超过并发数量会抛io.github.resilience4j.ratelimiter.RequestNotPermitted异常，可以自己扩大异常范围，这样其他异常也可以拦截
     */
    public RestResponse<String> rateLimiterFallback(Integer id, Exception ex) {
        log.error("方法降级中：rateLimiter开启熔断，调用resilience-rateLimiter的fallback方法了,异常信息：",ex);
        // 熔断开启后，会抛出RequestNotPermitted异常，导致即使服务接口正常，也无法正确返回结果，给出友好提示
        String errorMsg = "根据id="+id+"，查询接口超过，rateLimiter开启熔断，走到了fallback方法，可以给出友好提示信息";

        return RestResponse.success(errorMsg);
    }

}