package com.dessert.mall.module.user_address.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.user_address.entity.UserAddress;
import com.dessert.mall.module.user_address.mapper.UserAddressMapper;
import com.dessert.mall.module.user_address.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 收货地址Service实现类
 */
@Service
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements UserAddressService {

    @Autowired
    private UserAddressMapper userAddressMapper;

    @Override
    public IPage<UserAddress> pageQuery(Integer current, Integer size, UserAddress entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<UserAddress> records = userAddressMapper.pageQuery(entity, offset, limit);
        Long total = userAddressMapper.countQuery(entity);

        Page<UserAddress> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<UserAddress> listQuery(UserAddress entity) {
        return userAddressMapper.listQuery(entity);
    }

    @Override
    public UserAddress getById(Long id) {
        return userAddressMapper.getById(id);
    }

}
