package com.dessert.mall.module.user_address.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.user_address.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 收货地址Mapper接口
 */
@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {

    /**
     * 分页查询
     */
    List<UserAddress> pageQuery(@Param("entity") UserAddress entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") UserAddress entity);

    /**
     * 列表查询（不分页）
     */
    List<UserAddress> listQuery(@Param("entity") UserAddress entity);

    /**
     * 根据ID查询
     */
    UserAddress getById(@Param("id") Long id);

}
