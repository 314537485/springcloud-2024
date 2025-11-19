package com.pgf.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 请求参数
 *
 * @author pangf
 * @date 2024-06-20 19:13
 */
@Data
public class PayRequest implements Serializable {

    /**
     * 支付流水号
     */
    private String payNo;

    /**
     * 用户账号id
     */
    private Integer userId;

    /**
     * 交易金额
     */
    private Integer amount;
}