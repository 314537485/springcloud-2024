package com.pgf.controller;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com.pgf.entity.Pay;
import com.pgf.enums.CustomHttpCodeEnum;
import com.pgf.exception.BusinessException;
import com.pgf.request.PayRequest;
import com.pgf.request.PaySaveRequest;
import com.pgf.vo.PayVO;
import com.pgf.vo.RestResponse;
import jakarta.validation.Valid;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import com.pgf.service.PayService;

/**
  * 支付交易表
  *
  * @author pangf
  * @date 2024-06-20 18:01
  */
@Validated
@RestController
@RequestMapping("/pay")
public class PayController {

    @Resource
    private PayService payService;

    /**
     * 列表查询
     *
     * @param request 请求参数
     * @return RestResponse
     */
    @PostMapping("/list")
    public RestResponse<List<PayVO>> list(@RequestBody PayRequest request) {
        List<PayVO> list = payService.listByPage(request);
        return RestResponse.success(list);
    }

    /**
     * 新增或修改
     *
     * @param request 请求参数
     * @return RestResponse
     */
    @PostMapping("/saveOrUpdate")
    public RestResponse<Boolean> save( @Valid @RequestBody PaySaveRequest request){
        Pay pay = new Pay();
        BeanUtils.copyProperties(request, pay);
        boolean result = payService.saveOrUpdate(pay);
        return RestResponse.success(result);
    }

    /**
     * 查看详情
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/detail")
    public RestResponse<PayVO> detail(@RequestParam("id") Integer id){
        Pay result = payService.getById(id);
        PayVO vo = new PayVO();
        BeanUtils.copyProperties(result, vo);
        vo.setPayNo(vo.getPayNo()+"-[8001服务查询结果]");
        return RestResponse.success(vo);
    }

    /**
     * 删除
     *
     * @param id 主键id
     * @return RestResponse
     */
    @PostMapping("/delete")
    public RestResponse delete(@RequestParam("id") Integer id){
        // 模拟业务自定义异常
        if (id > 10) {
            throw new BusinessException(CustomHttpCodeEnum.CUSTOM_001);
        }
        boolean result = payService.removeById(id);
        if (result){
            return RestResponse.success(result);
        }
        return RestResponse.fail();
    }

    /**
     * 模拟feign调用自定义异常
     *
     * @param id 主键id
     * @return RestResponse
     */
    @PostMapping("/demo/exception")
    public RestResponse<Object> demoCustomerException(@RequestParam("id") Integer id){
        // 模拟业务自定义异常
        if (id > 10) {
            throw new BusinessException(CustomHttpCodeEnum.CUSTOM_001);
        }
        boolean result = payService.removeById(id);
        if (result){
            return RestResponse.success(result);
        }
        return RestResponse.fail();
    }

    /**
     * 模拟feign调用超时
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/demo/timeOut")
    public RestResponse<PayVO> demoTimeOut(@RequestParam("id") Integer id){
        PayVO vo = new PayVO();
        Pay result = payService.getById(id);
        try {
            BeanUtils.copyProperties(result, vo);
            vo.setPayNo(vo.getPayNo()+"-[8001服务查询结果]");
            TimeUnit.SECONDS.sleep(62);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        return RestResponse.success(vo);
    }
}