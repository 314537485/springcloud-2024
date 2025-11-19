package com.pgf.enums;

import lombok.Getter;

/**
 * 自定义状态码枚举
 *
 * @author pangf
 * @date 2024-11-05 10:00
 */
@Getter
public enum CustomHttpCodeEnum {
    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    CUSTOM_001(1001, "业务校验demo，操作不合法"),
    DEFAULT_BUSINESS_ERROR(999, "业务异常");

    /**
     * 状态码
     */
    private final int code;
    /**
     * 消息内容
     */
    private final String msg;

    CustomHttpCodeEnum(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
