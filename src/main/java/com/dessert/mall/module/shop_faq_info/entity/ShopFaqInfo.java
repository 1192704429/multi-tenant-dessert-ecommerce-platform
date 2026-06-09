package com.dessert.mall.module.shop_faq_info.entity;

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
 * @description: 店铺FAQ实体类
 */
@Data
@TableName("shop_faq_info")
public class ShopFaqInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 所属店铺(shop_info:id:shop_name) */
    private Long shopId;
    /** 问题 */
    private String question;
    /** 答案 */
    private String answer;
    /** 排序 */
    private Integer sortNum;
    /** 状态[0:禁用,1:启用] */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 店铺名称（关联查询） */
    @TableField(exist = false)
    private String shopName;

}
