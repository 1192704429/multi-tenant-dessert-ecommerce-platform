package com.dessert.mall.vo;

import lombok.Data;

/**
 * C 端展示的店铺信息（不含敏感资质字段）
 */
@Data
public class ClientShopVO {

    private Long id;

    private String shopName;

    private String logo;

    private String shopCover;

    private String description;

    private String contactPhone;

    private String contactEmail;

    private String address;

    private String businessScope;

}
