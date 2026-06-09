package com.dessert.mall.vo;

import lombok.Builder;
import lombok.Data;

/**
 * C 端 FAQ 语义检索命中结果。
 */
@Data
@Builder
public class ClientFaqSearchHitVO {

    private Long faqId;
    private Long shopId;
    private String shopName;
    private String question;
    private String answer;
    private Double score;
}
