package com.pgf.controller;

import com.pgf.request.PayRequest;
import com.pgf.request.PaySaveRequest;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

/**
 * 订单服务，模拟调用支付服务（cloud-provider-payment8001）
 *
 * @author pangf
 * @date 2024-11-06 17:52
 */
@RestController
@RequestMapping("/consumer")
public class OrderController {

    // 写死ip地址硬编码
//    private static final String paymentServiceUrl = "http://localhost:8001";

    // 注册中心上的微服务名
    private static final String paymentServiceUrl = "http://cloud-payment-service";


    @Resource
    private RestTemplate restTemplate;

    /**
     * 列表查询
     *
     * @param request 请求参数
     * @return RestResponse
     */
    @PostMapping("/list")
    public RestResponse list(@RequestBody PayRequest request) {
        return restTemplate.postForObject(paymentServiceUrl + "/payment/pay/list", request, RestResponse.class);
    }

    /**
     * 新增或修改
     *
     * @param request 请求参数
     * @return RestResponse
     */
    @PostMapping("/saveOrUpdate")
    public RestResponse save( @Valid @RequestBody PaySaveRequest request){
        return restTemplate.postForObject(paymentServiceUrl + "/payment/pay/saveOrUpdate", request, RestResponse.class);
    }

    /**
     * 查看详情
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/detail")
    public RestResponse<PayVO> detail(@RequestParam("id") Integer id){
        return restTemplate.getForObject(paymentServiceUrl + "/payment/pay/detail?id=" + id, RestResponse.class);
    }

    /**
     * 删除
     *
     * @param id 主键id
     * @return RestResponse
     */
    @PostMapping("/delete")
    public RestResponse delete(@RequestParam("id") Integer id){
        MultiValueMap<String, Object> formData = new LinkedMultiValueMap<>();
        formData.add("id", id);
        // 设置请求头为application/x-www-form-urlencoded
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        // 创建HttpEntity，包装表单数据和请求头
        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(formData, headers);

        return restTemplate.postForObject(paymentServiceUrl + "/payment/pay/delete", requestEntity, RestResponse.class);
    }
}