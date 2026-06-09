package com.dessert.mall.basic.service.impl;

import com.dessert.mall.basic.mapper.EchartsMapper;
import com.dessert.mall.basic.service.EchartsService;
import com.dessert.mall.vo.EchartsDataVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EchartsServiceImpl implements EchartsService {

    @Autowired
    private EchartsMapper echartsMapper;

    /**
     * 管理员/商家用户角色分布
     */
    @Override
    public List<EchartsDataVO> countUserByRoleType(String roleType) {
        return echartsMapper.countUserByRoleType(roleType);
    }

    /**
     * 订单状态分布
     */
    @Override
    public List<EchartsDataVO> countOrderByStatus(Integer status, String startTime, String endTime, Long shopId) {
        return echartsMapper.countOrderByStatus(status, startTime, endTime, shopId);
    }

    /**
     * 商品分类分布
     */
    @Override
    public List<EchartsDataVO> countProductByCategory(Long categoryId, Integer status, Long shopId) {
        return echartsMapper.countProductByCategory(categoryId, status, shopId);
    }

    /**
     * 支付方式订单金额统计
     */
    @Override
    public List<EchartsDataVO> sumOrderAmountByPayType(Integer payType, String startTime, String endTime, Long shopId) {
        return echartsMapper.sumOrderAmountByPayType(payType, startTime, endTime, shopId);
    }

    /**
     * 用户性别分布
     */
    @Override
    public List<EchartsDataVO> countUserByGender(Integer gender, Integer status) {
        return echartsMapper.countUserByGender(gender, status);
    }

    /**
     * 店铺审核状态分布
     */
    @Override
    public List<EchartsDataVO> countShopByStatus(Integer status, String startTime, String endTime, Long shopId) {
        return echartsMapper.countShopByStatus(status, startTime, endTime, shopId);
    }

    /**
     * 店铺销售额排行
     */
    @Override
    public List<EchartsDataVO> sumOrderAmountByShop(Long shopId, Integer status, String startTime, String endTime, Integer topLimit) {
        return echartsMapper.sumOrderAmountByShop(shopId, status, startTime, endTime, topLimit);
    }

    /**
     * 店铺订单量排行
     */
    @Override
    public List<EchartsDataVO> countOrderByShop(Long shopId, Integer status, String startTime, String endTime, Integer topLimit) {
        return echartsMapper.countOrderByShop(shopId, status, startTime, endTime, topLimit);
    }

    /**
     * 月度销售趋势
     */
    @Override
    public List<EchartsDataVO> sumOrderAmountByMonth(Long shopId, Integer status, String startTime, String endTime) {
        return echartsMapper.sumOrderAmountByMonth(shopId, status, startTime, endTime);
    }

}
