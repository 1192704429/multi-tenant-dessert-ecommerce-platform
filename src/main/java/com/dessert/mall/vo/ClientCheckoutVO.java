package com.dessert.mall.vo;

import lombok.Data;

import java.util.List;

@Data
public class ClientCheckoutVO {

    /** 购物车 ID 列表 */
    private List<Long> cartIds;

    /** 收货地址 */
    private String address;

    /** 支付方式 1微信 2支付宝 */
    private Integer payType;

}
