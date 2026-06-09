package com.dessert.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClientCartItemVO {

    private Long id;

    private Long userId;

    private Long productId;

    private Integer quantity;

    private String productName;

    private String coverImg;

    private BigDecimal price;

    private Integer stockNum;

    private Long stockId;

    private String stockDescription;

    private Long shopId;

    private String shopName;

}
