package com.pgf.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * pay实体返回对象
 *
 * @author pangf
 * @date 2024-11-07 11:09
 */
@Data
public class PayVO implements Serializable {
    /**
     * 主键id
     */
    private Integer id;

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

    /**
     * 删除标识：0-不删除，1-删除
     */
    private Integer delFlag;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    /**
     * 修改时间
     */
    @DateTimeFormat
    private Date updateTime;
}