package com.pgf.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试controller
 *
 * @author pangf
 * @date 2025-11-13 16:34
 */
@Slf4j
@RestController
@RequestMapping("/gateway")
public class TestController {

    /**
     * 查看详情
     *
     * @param id 主键id
     * @return RestResponse
     */
    @GetMapping("/detail")
    public String detail(@RequestParam("id") Integer id){
        return "xxx";
    }
}