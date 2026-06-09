package com.dessert.mall.module.notice_info.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.dessert.mall.module.notice_info.entity.NoticeInfo;

import java.util.List;

/**
 * @author wuming
 * @description: 公告管理Service接口
 */
public interface NoticeInfoService extends IService<NoticeInfo> {

    /**
     * 分页查询
     */
    IPage<NoticeInfo> pageQuery(Integer current, Integer size, NoticeInfo entity);

    /**
     * 列表查询（不分页）
     */
    List<NoticeInfo> listQuery(NoticeInfo entity);

    /**
     * 根据ID查询
     */
    NoticeInfo getById(Long id);

}
