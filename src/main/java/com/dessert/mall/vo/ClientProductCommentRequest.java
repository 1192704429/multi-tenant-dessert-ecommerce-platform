package com.dessert.mall.vo;

import lombok.Data;

@Data
public class ClientProductCommentRequest {

    private Long orderId;

    private Long productId;

    /** 评分 1-5 */
    private Integer score;

    private String content;
}
