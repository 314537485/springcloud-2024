package com.pgf.exception;

import com.pgf.vo.RestResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.List;
import java.util.zip.DataFormatException;

/**
 * 全局异常处理
 *
 * @author pangf
 * @date 2024-06-21 14:28
 */
@Slf4j
@ControllerAdvice
public class BaseGlobalExceptionHandler {

    /**
     * 全局兜底异常处理
     *
     * @param exception 异常信息
     */
    @ResponseBody
    @ExceptionHandler(value = Exception.class)
    public RestResponse<String> exceptionHandler(Exception exception, HttpServletResponse response, HttpServletRequest request) {
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        log.error("系统异常，请求URI:{}，异常信息：", request.getRequestURI(), exception);
        RestResponse<String> r = new RestResponse<>();
        r.setCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
        r.setMsg(exception.getMessage());
//        r.setData(traceId);
        return r;
    }

    /**
     * 业务自定义异常处理
     *
     * @param exception 异常信息
     */
    @ResponseBody
    @ExceptionHandler(value = BusinessException.class)
    public RestResponse<String> exceptionHandler(BusinessException exception, HttpServletRequest request) {
//        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        log.error("业务异常，请求URI:{}，异常信息：", request.getRequestURI(), exception);
        RestResponse<String> r = new RestResponse<>();
        r.setCode(exception.getHttpCodeEnum().getCode());
        r.setMsg(exception.getMessage());
//        r.setData(traceId);
        return r;
    }

    /**
     * 404异常处理
     *
     * @param exception 异常信息
     */
    @ResponseBody
    @ExceptionHandler(value = NoHandlerFoundException.class)
    public RestResponse<String> NotFoundExceptionHandler(Exception exception, HttpServletResponse response, HttpServletRequest request) {
        log.error("404异常，请求URI:{}，异常信息：", request.getRequestURI(), exception);
        RestResponse<String> r = new RestResponse<>();
        r.setCode(HttpStatus.NOT_FOUND.value());
        r.setMsg(exception.getMessage());
//        r.setData(traceId);
        return r;
    }

    /**
     * 客户端异常处理
     *
     * @param exception 异常信息
     */
    @ResponseBody
    @ExceptionHandler(value = {
            HttpMessageNotReadableException.class,
            ConstraintViolationException.class,
            DataFormatException.class})
    public RestResponse<String> clientExceptionHandler(Exception exception, HttpServletRequest request) {
        log.error("客户端异常，请求URI:{}，异常信息：", request.getRequestURI(), exception);
        String errorPrefix = "";
        if (exception instanceof HttpMessageNotReadableException) {
            errorPrefix = "请求体格式错误：";
        } else if (exception instanceof ConstraintViolationException) {
            errorPrefix = "请求参数校验错误：";
        } else if (exception instanceof DataFormatException) {
            errorPrefix = "请求参数格式错误：";
        }
        RestResponse<String> r = new RestResponse<>();
        r.setCode(HttpStatus.BAD_REQUEST.value());
        r.setMsg(errorPrefix+exception.getMessage());
//        r.setData(traceId);
        return r;
    }

    /**
     * 请求方法不合法
     *
     * @param exception 异常信息
     */
    @ResponseBody
    @ExceptionHandler(value = HttpRequestMethodNotSupportedException.class)
    public RestResponse<String> methodNotSupportedExceptionHandler(Exception exception, HttpServletRequest request) {
        log.error("请求方法不合法，请求URI:{}，异常信息：", request.getRequestURI(), exception);
        RestResponse<String> r = new RestResponse<>();
        r.setCode(HttpStatus.METHOD_NOT_ALLOWED.value());
        r.setMsg("请求方法不合法：["+exception.getMessage()+"]");
//        r.setData(traceId);
        return r;
    }

    /**
     * 参数缺失校验-主要针对get请求
     *
     * @param ex 异常信息
     */
    @ResponseBody
    @ExceptionHandler(value = MissingServletRequestParameterException.class)
    public RestResponse<String> missingParamExceptionHandler(MissingServletRequestParameterException ex, HttpServletRequest request) {
        log.error("参数缺失，请求URI:{}，异常信息：", request.getRequestURI(), ex);

        StringBuilder sb = new StringBuilder("请求参数缺失：");
        sb.append("[接口方法：" + request.getRequestURI());
        sb.append(",所需字段：" + ex.getParameterName());
        sb.append(",字段类型：" + ex.getParameterType() + "]");

        RestResponse<String> r = new RestResponse<>();
        r.setCode(HttpStatus.BAD_REQUEST.value());
        r.setMsg(sb.toString());
//        r.setMsg("参数缺失：" + ex.getMessage());
//        r.setData(traceId);
        return r;
    }

    /**
     * 参数效验异常处理器-主要针对post请求
     *
     * @param e 参数验证异常
     */
    @ResponseBody
    @ExceptionHandler(value={MethodArgumentNotValidException.class})
    public RestResponse<String> parameterExceptionHandler(MethodArgumentNotValidException e) {
        // 这里可以不用打印异常信息，控制台太多了看着也不爽，都是参数校验错误
         log.error("全局参数校验-参数错误，错误信息：", e);
        // 获取异常信息
        BindingResult exceptions = e.getBindingResult();

        // 将所有错误参数拼接成一个字符串返回
        StringBuilder sb = new StringBuilder("参数错误：[");

        List<FieldError> fieldErrors = exceptions.getFieldErrors();
        for (FieldError item : fieldErrors) {
            sb.append(item.getField())
                    .append(":")
                    .append(item.getDefaultMessage())
                    .append(",");
        }
        sb.deleteCharAt(sb.length() - 1);
        sb.append("]");

        String msg = sb.toString();
        RestResponse<String> r = new RestResponse<>();
        r.setCode(HttpStatus.BAD_REQUEST.value());
        r.setMsg(msg);
        return r;
    }
}