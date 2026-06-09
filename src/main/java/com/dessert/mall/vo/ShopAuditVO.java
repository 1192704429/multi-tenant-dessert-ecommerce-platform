package com.dessert.mall.vo;

import lombok.Data;

/**
 * 商家入驻审核请求体
 */
@Data
public class ShopAuditVO {

    /** 店铺ID */
    private Long id;

    /** 审核状态：1-通过，2-拒绝 */
    private Integer status;

    /** 拒绝原因（拒绝时必填） */
    private String rejectReason;

}
