package com.pgf.controller;

import cn.hutool.core.date.DateUtil;
import com.pgf.api.PaymentFeignApi;
import com.pgf.entity.ApiPayRequest;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

/**
 * 订单服务，模拟通过feign接口调用支付服务（cloud-provider-payment8001）
 *
 * @author pangf
 * @date 2024-11-06 17:52
 */
@Slf4j
@RestController
@RequestMapping("/feign")
public class OrderByFeignController {
    @Resource
    private PaymentFeignApi paymentFeignApi;

    /**
     * 列表查询
     *
     * @param request 请求参数
     * @return RestResponse
     */
    @PostMapping("/list")
    public RestResponse list(@RequestBody ApiPayRequest request) {
        RestResponse<List<PayVO>> list = paymentFeignApi.list(request);
        return list;
    }

    /**
     * 新增或修改
     *
     * @param request 请求参数
     * @return RestResponse
     */
    @PostMapping("/saveOrUpdate")
    public RestResponse save( @Valid @RequestBody ApiPayRequest request){
        return paymentFeignApi.save(request);
    }

    /**
     * 查看详情
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/detail")
    public RestResponse<PayVO> detail(@RequestParam("id") Integer id){
        log.info("feign调用-开始,时间:{}", DateUtil.now());
        RestResponse<PayVO> detail = paymentFeignApi.detail(id);
        log.info("feign调用-结束,时间:{}", DateUtil.now());
        return detail;
    }

    /**
     * 删除
     *
     * @param id 主键id
     * @return RestResponse
     */
    @PostMapping("/delete")
    public RestResponse delete(@RequestParam("id") Integer id){
        return paymentFeignApi.delete(id);
    }

    /**
     * 模拟feign调用自定义异常
     *
     * @param id 主键id
     * @return RestResponse
     */
    @PostMapping("/demo/customer/exception")
    public RestResponse demoCustomerException(@RequestParam("id") Integer id){
        return paymentFeignApi.delete(id);
    }

    /**
     * 模拟feign调用超时
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/demo/timeOut")
    public RestResponse<PayVO> demoTimeOut(@RequestParam("id") Integer id){
        log.info("feign调用-开始时间:{}", DateUtil.now());
        RestResponse<PayVO> detail = paymentFeignApi.demoTimeOut(id);
        log.info("feign调用-结束时间:{}", DateUtil.now());
        return detail;
    }
}