package com.dessert.mall.module.shop_info.entity;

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
 * @description: 店铺信息实体类
 */
@Data
@TableName("shop_info")
public class ShopInfo implements Serializable {

    private static final long serialVersionUID=1L;

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;
    /** 所属商家(sys_user:id:username) */
    private Long userId;
    /** 店铺名称 */
    private String shopName;
    /** 店铺LOGO */
    private String logo;
    /** 店铺封面 */
    private String shopCover;
    /** 店铺描述 */
    private String description;
    /** 联系电话 */
    private String contactPhone;
    /** 联系邮箱 */
    private String contactEmail;
    /** 店铺地址 */
    private String address;
    /** 营业执照 */
    private String businessLicense;
    /** 法人身份证正面 */
    private String idCardFront;
    /** 法人身份证反面 */
    private String idCardBack;
    /** 法人姓名 */
    private String legalPerson;
    /** 经营范围 */
    private String businessScope;
    /** 审核状态 */
    private Integer status;
    /** 拒绝原因 */
    private String rejectReason;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;


}
