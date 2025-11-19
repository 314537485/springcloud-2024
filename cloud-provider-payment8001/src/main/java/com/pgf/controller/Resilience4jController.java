package com.pgf.controller;

import cn.hutool.core.date.DateUtil;
import com.pgf.entity.Pay;
import com.pgf.exception.BusinessException;
import com.pgf.service.PayService;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.util.StopWatch;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Resilience4j示例
 *
 * @author pangf
 * @date 2025-02-19 14:12
 */
@Slf4j
@RestController
@RequestMapping("/resilience4j")
public class Resilience4jController {

    @Resource
    private PayService payService;

    /**
     * CircuitBreaker示例
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/circuitBreaker")
    public RestResponse<PayVO> circuitBreaker(@RequestParam("id") Integer id){
        if (id < 0) {
            /*
             * 由于业务自定义异常，code码!=500，所以调用方通过feign接口调用可以返回如下
             *
             * {
             *     "code": 999,
             *     "data": null,
             *     "msg": "id不能小于0",
             *     "timestamp": 1739959220328
             * }
             */
//            throw new BusinessException("id不能小于0");
            /*
             * 如果直接抛出RuntimeException，code码=500，则会被FeignException拦截并处理，返回结果如下
             *{
             *     "code": 500,
             *     "data": null,
             *     "msg": "[500] during [GET] to [http://cloud-payment-service/payment/resilience4j/circuitBreaker?id=-1] [Resilience4jFeignApi#circuitBreaker(Integer)]: [{\"code\":500,\"data\":null,\"msg\":\"id不能小于0\",\"timestamp\":1739959535917}]",
             *     "timestamp": 1739959586573
             * }
             */
            throw new RuntimeException("id不能小于0");
        }

        Pay result = payService.getById(id);
        PayVO vo = new PayVO();
        BeanUtils.copyProperties(result, vo);
        vo.setPayNo("resilience-"+vo.getPayNo()+"-[8001服务查询结果]");
        return RestResponse.success(vo);
    }
    /**
     * CircuitBreaker示例
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/timeLimiter")
    public RestResponse<PayVO> timeLimiter(@RequestParam("id") Integer id){
        if (id < 0) {
            /*
             * 由于业务自定义异常，code码!=500，所以调用方通过feign接口调用可以返回如下
             *
             * {
             *     "code": 999,
             *     "data": null,
             *     "msg": "id不能小于0",
             *     "timestamp": 1739959220328
             * }
             */
//            throw new BusinessException("id不能小于0");
            /*
             * 如果直接抛出RuntimeException，code码=500，则会被FeignException拦截并处理，返回结果如下
             *{
             *     "code": 500,
             *     "data": null,
             *     "msg": "[500] during [GET] to [http://cloud-payment-service/payment/resilience4j/circuitBreaker?id=-1] [Resilience4jFeignApi#circuitBreaker(Integer)]: [{\"code\":500,\"data\":null,\"msg\":\"id不能小于0\",\"timestamp\":1739959535917}]",
             *     "timestamp": 1739959586573
             * }
             */
            throw new RuntimeException("id不能小于0");
        }
        doTimeOut();
        Pay result = payService.getById(id);
        PayVO vo = new PayVO();
        BeanUtils.copyProperties(result, vo);
        vo.setPayNo("resilience-"+vo.getPayNo()+"-[8001服务查询结果]");
        return RestResponse.success(vo);
    }

    /**
     * 异步任务-模拟超时
     */
    public void doTimeOut() {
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
        log.info("异步任务-耗时(ms):" + stopWatch.getTotalTimeMillis());
    }
}