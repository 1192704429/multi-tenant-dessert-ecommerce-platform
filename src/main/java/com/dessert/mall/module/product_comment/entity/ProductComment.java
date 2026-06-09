package com.dessert.mall.module.product_comment.entity;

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
 * @description: 商品评论实体类
 */
@Data
@TableName("product_comment")
public class ProductComment implements Serializable {

    private static final long serialVersionUID=1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 商品(product_info:id:product_name) */
    private Long productId;
    /** 用户(user_info:id:username) */
    private Long userId;
    /** 评论内容 */
    private String content;
    /** 评分 */
    private Integer score;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /** 用户名（关联查询） */
    @TableField(exist = false)
    private String userName;

    /** 用户昵称（关联查询） */
    @TableField(exist = false)
    private String userNickname;

    /** 用户头像（关联查询） */
    @TableField(exist = false)
    private String userAvatar;

}
