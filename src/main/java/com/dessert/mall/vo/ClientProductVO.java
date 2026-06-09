package com.dessert.mall.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ClientProductVO {

    private Long id;

    private String productName;

    private String coverImg;

    private String images;

    private String description;

    private Long shopId;

    private String shopName;

    private Long categoryId;

    private String categoryName;

    private BigDecimal price;

    private Integer stockNum;

    /** 商品规格列表（详情页） */
    private List<ClientProductStockVO> stockList;

    /** 商品详情页返回的店铺信息 */
    private ClientShopVO shopInfo;

    /** 商品评价列表 */
    private List<ClientProductCommentVO> comments;

    /** 评价数量 */
    private Integer commentCount;

    /** 平均评分（保留一位小数） */
    private Double avgScore;

    /** 当前用户是否已收藏（登录态下返回） */
    private Boolean favorited;

}
