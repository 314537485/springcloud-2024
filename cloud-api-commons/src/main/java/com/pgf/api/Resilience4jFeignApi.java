package com.pgf.api;

import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Payment服务-Resilience4j-feign接口
 * <p>
 *
 * 注意：默认情况下，FeignClient的name属性（别名为value）值用于指定目标服务的名称
 * 如果被@FeignClient标记的多个接口，name相同时，会报错如下：
 * 报错信息：The bean 'cloud-payment-service.FeignClientSpecification' could not be registered. A bean with that name has already been defined and overriding is disabled.
 * 解决办法：添加contextId属性（整个应用中唯一），如果不指定contextId，默认使用name属性的值作为上下文标识符
 *
 * @author pangf
 * @date 2025-02-19 14:22
 */
@FeignClient(contextId = "resilience4j", value = "cloud-payment-service", path = "/payment/resilience4j")
public interface Resilience4jFeignApi {

    /**
     * CircuitBreaker示例
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/circuitBreaker")
    RestResponse<PayVO> circuitBreaker(@RequestParam("id") Integer id);

    /**
     * TimeLimiter示例
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/timeLimiter")
    RestResponse<PayVO> timeLimiter(@RequestParam("id") Integer id);
}
