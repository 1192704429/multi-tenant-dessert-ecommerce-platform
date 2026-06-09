package com.dessert.mall.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClientProductStockVO {

    private Long id;

    private String description;

    private BigDecimal price;

    private Integer stockNum;

}
