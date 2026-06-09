package com.dessert.mall.basic.mapper;

import com.dessert.mall.vo.EchartsDataVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface EchartsMapper {

    /**
     * 管理员/商家用户角色分布
     */
    List<EchartsDataVO> countUserByRoleType(@Param("roleType") String roleType);

    /**
     * 订单状态分布
     */
    List<EchartsDataVO> countOrderByStatus(@Param("status") Integer status, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("shopId") Long shopId);

    /**
     * 商品分类分布
     */
    List<EchartsDataVO> countProductByCategory(@Param("categoryId") Long categoryId, @Param("status") Integer status, @Param("shopId") Long shopId);

    /**
     * 支付方式订单金额统计
     */
    List<EchartsDataVO> sumOrderAmountByPayType(@Param("payType") Integer payType, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("shopId") Long shopId);

    /**
     * 用户性别分布
     */
    List<EchartsDataVO> countUserByGender(@Param("gender") Integer gender, @Param("status") Integer status);

    /**
     * 店铺审核状态分布
     */
    List<EchartsDataVO> countShopByStatus(@Param("status") Integer status, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("shopId") Long shopId);

    /**
     * 店铺销售额排行
     */
    List<EchartsDataVO> sumOrderAmountByShop(@Param("shopId") Long shopId, @Param("status") Integer status,
                                             @Param("startTime") String startTime, @Param("endTime") String endTime,
                                             @Param("topLimit") Integer topLimit);

    /**
     * 店铺订单量排行
     */
    List<EchartsDataVO> countOrderByShop(@Param("shopId") Long shopId, @Param("status") Integer status,
                                         @Param("startTime") String startTime, @Param("endTime") String endTime,
                                         @Param("topLimit") Integer topLimit);

    /**
     * 月度销售趋势
     */
    List<EchartsDataVO> sumOrderAmountByMonth(@Param("shopId") Long shopId, @Param("status") Integer status,
                                              @Param("startTime") String startTime, @Param("endTime") String endTime);

}
