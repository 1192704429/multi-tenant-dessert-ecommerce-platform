package com.dessert.mall.module.notice_info.controller;

import com.dessert.mall.common.Result;
import com.dessert.mall.module.notice_info.entity.NoticeInfo;
import com.dessert.mall.module.notice_info.service.NoticeInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * @author wuming
 * @description: 公告管理Controller
 */
@RestController
@RequestMapping("/notice_info")
public class NoticeInfoController {

    @Autowired
    private NoticeInfoService noticeInfoService;

    /**
     * 分页查询公告管理列表
     */
    @PostMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer current,
                       @RequestParam(defaultValue = "10") Integer size,
                       @RequestBody(required = false) NoticeInfo entity) {
        if (entity == null) {
            entity = new NoticeInfo();
        }
        return Result.success(noticeInfoService.pageQuery(current, size, entity));
    }

    /**
     * 查询所有公告管理列表
     */
    @PostMapping("/list")
    public Result list(@RequestBody(required = false) NoticeInfo entity) {
        if (entity == null) {
            entity = new NoticeInfo();
        }
        List<NoticeInfo> list = noticeInfoService.listQuery(entity);
        return Result.success(list);
    }

    /**
     * 根据ID查询公告管理
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        NoticeInfo noticeInfo = noticeInfoService.getById(id);
        if (noticeInfo == null) {
            return Result.error("公告管理不存在");
        }
        return Result.success(noticeInfo);
    }

    /**
     * 新增公告管理
     */
    @PostMapping
    public Result save(@RequestBody NoticeInfo noticeInfo) {
        noticeInfo.setCreateTime(LocalDateTime.now());
        boolean success = noticeInfoService.save(noticeInfo);
        if (success) {
            return Result.success("新增成功", noticeInfo);
        }
        return Result.error("新增失败");
    }

    /**
     * 更新公告管理
     */
    @PutMapping
    public Result update(@RequestBody NoticeInfo noticeInfo) {
        boolean success = noticeInfoService.updateById(noticeInfo);
        if (success) {
            return Result.success("更新成功", noticeInfo);
        }
        return Result.error("更新失败");
    }

    /**
     * 根据ID删除公告管理
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        boolean success = noticeInfoService.removeById(id);
        if (success) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败");
    }

    /**
     * 批量删除公告管理
     */
    @DeleteMapping("/batch")
    public Result deleteBatch(@RequestBody List<Long> ids) {
        boolean success = noticeInfoService.removeByIds(ids);
        if (success) {
            return Result.success("批量删除成功");
        }
        return Result.error("批量删除失败");
    }

}
