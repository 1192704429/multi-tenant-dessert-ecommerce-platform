package com.dessert.mall.module.cart_info.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author wuming
 * @description: 购物车实体类
 */
@Data
@TableName("cart_info")
public class CartInfo implements Serializable {

    private static final long serialVersionUID=1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 用户(user_info:id:username) */
    private Long userId;
    /** 商品(product_info:id:product_name) */
    private Long productId;
    /** 库存规格(product_stock:id) */
    private Long stockId;
    /** 数量 */
    private Integer quantity;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;


}
