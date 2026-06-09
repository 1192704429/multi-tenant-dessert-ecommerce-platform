package com.dessert.mall.module.user_info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.user_info.entity.UserInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 用户Mapper接口
 */
@Mapper
public interface UserInfoMapper extends BaseMapper<UserInfo> {

    /**
     * 分页查询
     */
    List<UserInfo> pageQuery(@Param("entity") UserInfo entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") UserInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<UserInfo> listQuery(@Param("entity") UserInfo entity);

    /**
     * 根据ID查询
     */
    UserInfo getById(@Param("id") Long id);

}
