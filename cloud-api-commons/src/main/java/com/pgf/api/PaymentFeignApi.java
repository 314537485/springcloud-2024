package com.pgf.api;

import com.pgf.entity.ApiPayRequest;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import jakarta.validation.Valid;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Payment服务-feign接口
 *
 * @author pangf
 * @date 2024-11-25 15:52
 */
@FeignClient(value = "cloud-payment-service", path = "/payment/pay")
public interface PaymentFeignApi {

    /**
     * 列表查询
     *
     * @param request 请求参数
     * @return RestResponse
     */
    @PostMapping("/list")
    RestResponse<List<PayVO>> list(@RequestBody ApiPayRequest request);

    /**
     * 新增或修改
     *
     * @param request 请求参数
     * @return RestResponse
     */
    @PostMapping("/saveOrUpdate")
    RestResponse<Boolean> save( @Valid @RequestBody ApiPayRequest request);

    /**
     * 查看详情
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/detail")
    RestResponse<PayVO> detail(@RequestParam("id") Integer id);

    /**
     * 删除
     *
     * @param id 主键id
     * @return RestResponse
     */
    @PostMapping("/delete")
    RestResponse delete(@RequestParam("id") Integer id);

    /**
     * 模拟feign调用自定义异常
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/demo/timeOut")
    RestResponse<PayVO> demoCustomerException(@RequestParam("id") Integer id);

    /**
     * 模拟feign调用超时
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/demo/timeOut")
    RestResponse<PayVO> demoTimeOut(@RequestParam("id") Integer id);
}
