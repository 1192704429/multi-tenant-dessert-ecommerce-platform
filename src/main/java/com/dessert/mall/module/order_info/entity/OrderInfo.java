package com.dessert.mall.module.order_info.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * @author wuming
 * @description: 订单实体类
 */
@Data
@TableName("order_info")
public class OrderInfo implements Serializable {

    private static final long serialVersionUID=1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 订单编号(gen:OR) */
    private String orderNo;
    /** 用户(user_info:id:username) */
    private Long userId;
    /** 店铺(shop_info:id:shop_name) */
    private Long shopId;
    /** 订单金额 */
    private BigDecimal totalAmount;
    /** 订单状态 */
    private Integer status;
    /** 支付方式 */
    private Integer payType;
    /** 收货地址 */
    private String address;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 用户名（关联查询） */
    @TableField(exist = false)
    private String userName;
    /** 用户昵称（关联查询） */
    @TableField(exist = false)
    private String userNickname;
    /** 店铺名称（关联查询） */
    @TableField(exist = false)
    private String shopName;


}
