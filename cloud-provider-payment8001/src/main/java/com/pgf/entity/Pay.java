package com.pgf.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
  * 支付交易表
  *
  * @author pangf
  * @date 2024-06-20 18:01
  */
@Data
@TableName(value ="t_pay")
public class Pay implements Serializable {
    /**
     * 主键id
     */
    @TableId(type = IdType.AUTO)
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

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}