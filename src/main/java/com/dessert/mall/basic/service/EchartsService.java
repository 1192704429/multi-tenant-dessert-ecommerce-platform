package com.dessert.mall.basic.service;

import com.dessert.mall.vo.EchartsDataVO;

import java.util.List;

public interface EchartsService {

    /**
     * 管理员/商家用户角色分布
     */
    List<EchartsDataVO> countUserByRoleType(String roleType);

    /**
     * 订单状态分布
     */
    List<EchartsDataVO> countOrderByStatus(Integer status, String startTime, String endTime, Long shopId);

    /**
     * 商品分类分布
     */
    List<EchartsDataVO> countProductByCategory(Long categoryId, Integer status, Long shopId);

    /**
     * 支付方式订单金额统计
     */
    List<EchartsDataVO> sumOrderAmountByPayType(Integer payType, String startTime, String endTime, Long shopId);

    /**
     * 用户性别分布
     */
    List<EchartsDataVO> countUserByGender(Integer gender, Integer status);

    /**
     * 店铺审核状态分布
     */
    List<EchartsDataVO> countShopByStatus(Integer status, String startTime, String endTime, Long shopId);

    /**
     * 店铺销售额排行
     */
    List<EchartsDataVO> sumOrderAmountByShop(Long shopId, Integer status, String startTime, String endTime, Integer topLimit);

    /**
     * 店铺订单量排行
     */
    List<EchartsDataVO> countOrderByShop(Long shopId, Integer status, String startTime, String endTime, Integer topLimit);

    /**
     * 月度销售趋势
     */
    List<EchartsDataVO> sumOrderAmountByMonth(Long shopId, Integer status, String startTime, String endTime);

}
