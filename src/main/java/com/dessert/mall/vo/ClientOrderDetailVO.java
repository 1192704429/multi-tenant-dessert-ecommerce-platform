package com.dessert.mall.vo;

import com.dessert.mall.module.order_item.entity.OrderItem;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class ClientOrderDetailVO {

    private Long id;

    private String orderNo;

    private Long shopId;

    private String shopName;

    private BigDecimal totalAmount;

    private Integer status;

    private Integer payType;

    private String address;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    private List<OrderItem> items;

}
