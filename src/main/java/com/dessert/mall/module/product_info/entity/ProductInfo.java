package com.dessert.mall.module.product_info.entity;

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
 * @description: 商品信息实体类
 */
@Data
@TableName("product_info")
public class ProductInfo implements Serializable {

    private static final long serialVersionUID=1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 所属店铺(shop_info:id:shop_name) */
    private Long shopId;
    /** 所属分类(product_category:id:category_name) */
    private Long categoryId;
    /** 商品名称 */
    private String productName;
    /** 封面图 */
    private String coverImg;
    /** 商品图片 */
    private String images;
    /** 状态 */
    private Integer status;
    /** 商品详情 */
    private String description;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;


}
