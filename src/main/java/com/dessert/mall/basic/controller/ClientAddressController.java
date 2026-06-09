package com.dessert.mall.basic.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.dessert.mall.common.ClientScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.user_address.entity.UserAddress;
import com.dessert.mall.module.user_address.service.UserAddressService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Pattern;

/**
 * C 端收货地址管理
 */
@RestController
@RequestMapping("/client/address")
public class ClientAddressController {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    @Autowired
    private UserAddressService userAddressService;

    @Autowired
    private ClientScopeHelper clientScopeHelper;

    @GetMapping("/list")
    public Result list(HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        Long userId = clientScopeHelper.resolveUserId(request);
        UserAddress query = new UserAddress();
        query.setUserId(userId);
        return Result.success(userAddressService.listQuery(query));
    }

    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    public Result save(@RequestBody UserAddress body, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        Result validate = validateAddress(body);
        if (validate != null) {
            return validate;
        }
        Long userId = clientScopeHelper.resolveUserId(request);
        body.setUserId(userId);
        body.setCreateTime(LocalDateTime.now());
        if (body.getIsDefault() == null) {
            body.setIsDefault(countByUser(userId) == 0 ? 1 : 0);
        }
        if (Integer.valueOf(1).equals(body.getIsDefault())) {
            clearDefault(userId);
        }
        userAddressService.save(body);
        return Result.success("新增成功", body);
    }

    @PutMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    public Result update(@PathVariable Long id, @RequestBody UserAddress body, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        UserAddress exists = getOwnedAddress(id, request);
        if (exists == null) {
            return Result.error("地址不存在");
        }
        Result validate = validateAddress(body);
        if (validate != null) {
            return validate;
        }
        Long userId = clientScopeHelper.resolveUserId(request);
        exists.setReceiverName(body.getReceiverName().trim());
        exists.setReceiverPhone(body.getReceiverPhone().trim());
        exists.setAddress(body.getAddress().trim());
        if (body.getIsDefault() != null) {
            exists.setIsDefault(body.getIsDefault());
        }
        if (Integer.valueOf(1).equals(exists.getIsDefault())) {
            clearDefault(userId);
            exists.setIsDefault(1);
        }
        userAddressService.updateById(exists);
        return Result.success("更新成功", exists);
    }

    @PutMapping("/{id}/default")
    @Transactional(rollbackFor = Exception.class)
    public Result setDefault(@PathVariable Long id, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        UserAddress exists = getOwnedAddress(id, request);
        if (exists == null) {
            return Result.error("地址不存在");
        }
        Long userId = clientScopeHelper.resolveUserId(request);
        clearDefault(userId);
        exists.setIsDefault(1);
        userAddressService.updateById(exists);
        return Result.success("已设为默认地址", null);
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id, HttpServletRequest request) {
        Result loginCheck = clientScopeHelper.requireLogin(request);
        if (loginCheck != null) {
            return loginCheck;
        }
        UserAddress exists = getOwnedAddress(id, request);
        if (exists == null) {
            return Result.error("地址不存在");
        }
        userAddressService.removeById(id);
        if (Integer.valueOf(1).equals(exists.getIsDefault())) {
            Long userId = clientScopeHelper.resolveUserId(request);
            UserAddress query = new UserAddress();
            query.setUserId(userId);
            List<UserAddress> rest = userAddressService.listQuery(query);
            if (!rest.isEmpty()) {
                UserAddress first = rest.get(0);
                first.setIsDefault(1);
                userAddressService.updateById(first);
            }
        }
        return Result.success("删除成功", null);
    }

    private UserAddress getOwnedAddress(Long id, HttpServletRequest request) {
        Long userId = clientScopeHelper.resolveUserId(request);
        UserAddress address = userAddressService.getById(id);
        if (address == null || !userId.equals(address.getUserId())) {
            return null;
        }
        return address;
    }

    private long countByUser(Long userId) {
        LambdaQueryWrapper<UserAddress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId);
        return userAddressService.count(wrapper);
    }

    private void clearDefault(Long userId) {
        LambdaUpdateWrapper<UserAddress> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(UserAddress::getUserId, userId).set(UserAddress::getIsDefault, 0);
        userAddressService.update(wrapper);
    }

    private Result validateAddress(UserAddress body) {
        if (body == null || StrUtil.isBlank(body.getReceiverName())) {
            return Result.error("收货人不能为空");
        }
        if (StrUtil.isBlank(body.getReceiverPhone())) {
            return Result.error("联系电话不能为空");
        }
        if (!PHONE_PATTERN.matcher(body.getReceiverPhone().trim()).matches()) {
            return Result.error("手机号格式不正确");
        }
        if (StrUtil.isBlank(body.getAddress())) {
            return Result.error("详细地址不能为空");
        }
        return null;
    }

}
