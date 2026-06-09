package com.dessert.mall.module.notice_info.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dessert.mall.module.notice_info.entity.NoticeInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author wuming
 * @description: 公告管理Mapper接口
 */
@Mapper
public interface NoticeInfoMapper extends BaseMapper<NoticeInfo> {

    /**
     * 分页查询
     */
    List<NoticeInfo> pageQuery(@Param("entity") NoticeInfo entity,
                             @Param("offset") Long offset,
                             @Param("limit") Long limit);

    /**
     * 查询总数
     */
    Long countQuery(@Param("entity") NoticeInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<NoticeInfo> listQuery(@Param("entity") NoticeInfo entity);

    /**
     * 根据ID查询
     */
    NoticeInfo getById(@Param("id") Long id);

}
