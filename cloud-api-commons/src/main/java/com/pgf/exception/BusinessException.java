package com.pgf.exception;

import com.pgf.enums.CustomHttpCodeEnum;
import lombok.Getter;

/**
 * 业务系统异常
 *
 * @author pangf
 * @date 2024-11-04 19:21
 */
@Getter
public class BusinessException extends RuntimeException {
    // 自定义状态码枚举
    private final CustomHttpCodeEnum httpCodeEnum;


    /**
     * 根据异常枚举构造响应状态码和消息内容
     *
     * @param httpCodeEnum 状态码枚举
     */
    public BusinessException(CustomHttpCodeEnum httpCodeEnum){
        super(httpCodeEnum.getMsg());
        this.httpCodeEnum = httpCodeEnum;
    }

    /**
     * 业务异常构造器，使用默认的[999]状态码
     * @see CustomHttpCodeEnum#DEFAULT_BUSINESS_ERROR
     *
     * @param message 异常描述
     */
    public BusinessException(String message) {
        super(message);
        this.httpCodeEnum = CustomHttpCodeEnum.DEFAULT_BUSINESS_ERROR;
    }

    /**
     * 用异常枚举和异常原因，构造自定义异常
     *
     * @param httpCodeEnum http状态枚举
     * @param cause        异常原因
     */
    public BusinessException(CustomHttpCodeEnum httpCodeEnum, Throwable cause) {
        super(httpCodeEnum.getMsg(), cause);
        this.httpCodeEnum = httpCodeEnum;
    }

    /**
     * 根据异常消息和异常原因，构造自定义异常，用默认业务异常状态码[999]
     * @see CustomHttpCodeEnum#DEFAULT_BUSINESS_ERROR
     *
     * @param message 异常信息
     * @param cause   异常原因
     */
    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.httpCodeEnum = CustomHttpCodeEnum.DEFAULT_BUSINESS_ERROR;
    }
}