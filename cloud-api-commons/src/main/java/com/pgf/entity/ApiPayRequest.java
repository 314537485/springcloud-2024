package com.pgf.entity;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.io.Serializable;

/**
 * feign接口请求参数
 * 说明：可以和要调用的【目标方法】不是一个实体对象，但是类中的【属性名】和【类型】要一致
 *
 * @author pangf
 * @date 2024-11-25 15:47
 */
@Data
public class ApiPayRequest implements Serializable {
    /**
     * 支付流水号
     */
    @NotEmpty(message = "支付流水号不能为空")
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