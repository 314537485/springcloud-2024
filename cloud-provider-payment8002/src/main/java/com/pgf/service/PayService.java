package com.pgf.service;

import com.pgf.entity.Pay;
import com.baomidou.mybatisplus.extension.service.IService;
import com.pgf.request.PayRequest;
import com.pgf.vo.PayVO;

import java.util.List;

/**
 * 支付交易表service
 *
 * @author pangf
 * @date 2024-06-20 18:01
 */
public interface PayService extends IService<Pay> {

    /**
     * 列表
     *
     * @param request 请求参数
     */
    List<PayVO> listByPage(PayRequest request);
}
