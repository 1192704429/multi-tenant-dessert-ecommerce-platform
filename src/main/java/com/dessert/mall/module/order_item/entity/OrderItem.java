package com.dessert.mall.module.order_item.entity;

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
 * @description: 订单商品实体类
 */
@Data
@TableName("order_item")
public class OrderItem implements Serializable {

    private static final long serialVersionUID=1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 订单(order_info:id:order_no) */
    private Long orderId;
    /** 商品(product_info:id:product_name) */
    private Long productId;
    /** 单价 */
    private BigDecimal price;
    /** 数量 */
    private Integer quantity;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 关联商品名称（查询填充） */
    @TableField(exist = false)
    private String productName;
    /** 关联商品封面（查询填充） */
    @TableField(exist = false)
    private String coverImg;

    /** 当前用户是否已评价该商品 */
    @TableField(exist = false)
    private Boolean commented;

    /** 查询参数：按店铺过滤（关联订单） */
    @TableField(exist = false)
    private Long shopId;


}
