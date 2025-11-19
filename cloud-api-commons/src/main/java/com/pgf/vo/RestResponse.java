package com.pgf.vo;

import lombok.Data;
import org.springframework.http.HttpStatus;

import java.io.Serial;
import java.io.Serializable;

/**
 * 响应结果
 *
 * @author pangf
 * @date 2024-06-20 18:52
 */
@Data
public class RestResponse<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 9056409878091544543L;

    /**
     * 状态码
     */
    private int code;
    /**
     * 响应数据
     */
    private T data;
    /**
     * 提示消息
     */
    private String msg;
    /**
     * 时间戳
     */
    private long timestamp;

    public RestResponse() {
        this.timestamp = System.currentTimeMillis();
    }

    /**
     * 返回默认的code=200，msg=OK
     *
     * @param data 响应数据
     */
    public RestResponse(T data) {
        this.data = data;
        this.code = HttpStatus.OK.value();
        this.msg = HttpStatus.OK.getReasonPhrase();
    }

    /**
     * 根据传入参数：code，data，msg 构造响应结果
     *
     * @param code 状态码
     * @param data 响应数据
     * @param msg  响应消息
     */
    public RestResponse(int code, T data, String msg) {
        this.code = code;
        this.data = data;
        this.msg = msg;
    }

    /**
     * 响应成功方法，根据传入的data，构造响应结果
     *
     * @param data 响应数据
     * @return com.pgf.vo.RestResponse<T>
     */
    public static <T> RestResponse<T> success(T data) {
        RestResponse<T> response = new RestResponse<>();
        response.setCode(HttpStatus.OK.value());
        response.setData(data);
        response.setMsg("请求成功！");
        return response;
    }

    /**
     * 响应失败方法，返回的code=500，msg=操作失败
     */
    public static <T> RestResponse<T> fail() {
        RestResponse<T> response = new RestResponse<>();
        response.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.setMsg("操作失败");
        return response;
    }

    /**
     * 响应失败方法，根据传入的msg，构造响应结果
     *
     * @param msg 提示消息
     * @return com.pgf.vo.RestResponse<T>
     */
    public static <T> RestResponse<T> fail(String msg) {
        RestResponse<T> response = new RestResponse<>();
        response.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.setMsg(msg);
        return response;
    }

    /**
     * 响应失败方法，根据传入的code，msg，构造响应结果
     *
     * @param code 状态码
     * @param msg  提示消息
     * @return com.pgf.vo.RestResponse<T>
     */
    public static <T> RestResponse<T> fail(int code, String msg) {
        RestResponse<T> response = new RestResponse<>();
        response.setCode(code);
        response.setMsg(msg);
        return response;
    }
}