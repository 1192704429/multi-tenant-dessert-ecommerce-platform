package com.dessert.mall.module.notice_info.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dessert.mall.module.notice_info.entity.NoticeInfo;
import com.dessert.mall.module.notice_info.mapper.NoticeInfoMapper;
import com.dessert.mall.module.notice_info.service.NoticeInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author wuming
 * @description: 公告管理Service实现类
 */
@Service
public class NoticeInfoServiceImpl extends ServiceImpl<NoticeInfoMapper, NoticeInfo> implements NoticeInfoService {

    @Autowired
    private NoticeInfoMapper noticeInfoMapper;

    @Override
    public IPage<NoticeInfo> pageQuery(Integer current, Integer size, NoticeInfo entity) {
        Long offset = (long) (current - 1) * size;
        Long limit = (long) size;
        List<NoticeInfo> records = noticeInfoMapper.pageQuery(entity, offset, limit);
        Long total = noticeInfoMapper.countQuery(entity);

        Page<NoticeInfo> page = new Page<>(current, size);
        page.setRecords(records);
        page.setTotal(total);
        return page;
    }

    @Override
    public List<NoticeInfo> listQuery(NoticeInfo entity) {
        return noticeInfoMapper.listQuery(entity);
    }

    @Override
    public NoticeInfo getById(Long id) {
        return noticeInfoMapper.getById(id);
    }

}
