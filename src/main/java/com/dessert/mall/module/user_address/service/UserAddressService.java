package com.dessert.mall.module.user_address.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.user_address.entity.UserAddress;

import java.util.List;

/**
 * @author wuming
 * @description: 收货地址Service接口
 */
public interface UserAddressService extends IService<UserAddress> {

    /**
     * 分页查询
     */
    IPage<UserAddress> pageQuery(Integer current, Integer size, UserAddress entity);

    /**
     * 列表查询（不分页）
     */
    List<UserAddress> listQuery(UserAddress entity);

    /**
     * 根据ID查询
     */
    UserAddress getById(Long id);

}
