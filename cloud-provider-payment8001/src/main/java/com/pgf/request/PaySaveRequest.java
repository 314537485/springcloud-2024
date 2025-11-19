package com.pgf.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 请求参数
 *
 * @author pangf
 * @date 2024-06-20 19:13
 */
@Data
public class PaySaveRequest implements Serializable {

    /**
     * 支付流水号
     */
    @NotEmpty(message = "支付流水号不能为空")
    private String payNo;

    /**
     * 用户账号id
     */
    @NotNull(message = "用户账号id不能为空")
    private Integer userId;

    /**
     * 交易金额
     */
    @NotNull(message = "交易金额不能为空")
    private Integer amount;
}