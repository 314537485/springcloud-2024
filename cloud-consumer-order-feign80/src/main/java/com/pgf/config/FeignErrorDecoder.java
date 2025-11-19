package com.pgf.config;

import feign.Response;
import feign.Util;
import feign.codec.ErrorDecoder;

import java.nio.charset.StandardCharsets;

/**
 * feign异常处理
 *
 * @author pangf
 * @date 2025-02-19 17:14
 */
public class FeignErrorDecoder implements ErrorDecoder {
    @Override
    public Exception decode(String methodKey, Response response) {
        try {
            String body = Util.toString(response.body().asReader(StandardCharsets.UTF_8));
        } catch (Exception e){
            e.printStackTrace();
        } finally {

        }
        return null;
    }
}