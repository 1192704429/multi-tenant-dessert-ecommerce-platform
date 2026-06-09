package com.dessert.mall.module.product_stock.entity;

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
 * @description: 库存管理实体类
 */
@Data
@TableName("product_stock")
public class ProductStock implements Serializable {

    private static final long serialVersionUID=1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 关联商品(product_info:id:product_name) */
    private Long productId;
    /** 规格描述 */
    private String description;
    /** 销售价格 */
    private BigDecimal price;
    /** 库存数量 */
    private Integer stockNum;
    /** 预警数量 */
    private Integer warnNum;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 查询参数：仅低库存（stock_num <= warn_num） */
    @TableField(exist = false)
    private Integer warnFilter;

    /** 查询参数：按店铺过滤（关联商品） */
    @TableField(exist = false)
    private Long shopId;

    /** 关联商品名称（展示/搜索） */
    @TableField(exist = false)
    private String productName;

    /** 关联商品封面图 */
    @TableField(exist = false)
    private String coverImg;


}
