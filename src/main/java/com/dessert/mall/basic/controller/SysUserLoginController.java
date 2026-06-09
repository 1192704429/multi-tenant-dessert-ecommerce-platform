package com.dessert.mall.basic.controller;

import cn.hutool.core.util.StrUtil;
import com.dessert.mall.module.sys_user.entity.SysUser;
import com.dessert.mall.module.sys_user.service.SysUserService;
import com.dessert.mall.common.Result;
import com.dessert.mall.util.JwtUtil;
import com.dessert.mall.module.shop_info.entity.ShopInfo;
import com.dessert.mall.module.shop_info.service.ShopInfoService;
import com.dessert.mall.vo.LoginVO;
import com.dessert.mall.vo.MerchantRegisterVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * @author wuming
 * @description: 系统用户登录接口
 */
@RestController
@RequestMapping("/sys_user/login")
public class SysUserLoginController {

    static final Map<String, Long> TOKEN_CACHE_MAP = new HashMap<>();
    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    @Value("${check-captcha}")
    private boolean checkCaptcha;

    @Value("${spring.application.name}")
    private String secret;

    @Autowired
    private JwtUtil<LoginUser> jwtUtil;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private ShopInfoService shopInfoService;

    /**
     * 登录接口
     *
     * @param loginVO 登录信息
     */
    @PostMapping
    public Result login(@RequestBody LoginVO loginVO) {
        if (StrUtil.isEmpty(loginVO.getUsername())) {
            return Result.error("登录用户名不能为空");
        }
        if (StrUtil.isEmpty(loginVO.getPassword())) {
            return Result.error("登录密码不能为空");
        }
        // 是否开启验证码校验
        Result captchaResult = validateCaptcha(loginVO.getCaptcha(), loginVO.getCaptchaKey());
        if (captchaResult != null) {
            return captchaResult;
        }
        // 查询用户信息
        LambdaQueryWrapper<SysUser> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(SysUser::getUsername, loginVO.getUsername());
        SysUser sysUser = sysUserService.getOne(queryWrapper);
        // 校验用户信息
        if (sysUser == null) {
            return Result.error("用户不存在");
        }
        // 校验密码（数据库存明文，前端传 SHA256 密文，在代码中比对）
        if (!loginVO.getPassword().equals(sha256(sysUser.getPassword()))) {
            return Result.error("密码错误");
        }
        if (sysUser.getStatus() != null && sysUser.getStatus() == 0) {
            return Result.error("账号已被禁用，请联系平台管理员");
        }
        // 商家账号需校验店铺审核状态
        if ("merchant".equals(sysUser.getRoleType())) {
            Result shopCheckResult = validateMerchantShop(sysUser);
            if (shopCheckResult != null) {
                return shopCheckResult;
            }
        }
        // 组装登录用户信息
        LoginUser loginUser = new LoginUser();
        loginUser.setId(sysUser.getId());
        loginUser.setName(sysUser.getNickname());
        loginUser.setAvatar(StrUtil.isNotEmpty(sysUser.getAvatar()) ? sysUser.getAvatar() : "https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2022-05-20/1ef4592a-ff86-424a-845a-260a58a550a4_logo.jpg");
        loginUser.setIntroduction("I am a super administrator");
        loginUser.setRole(String.valueOf(sysUser.getRoleType()));
        String token = jwtUtil.createToken(loginUser);
        // 设置 token 到缓存中
        TOKEN_CACHE_MAP.put(token, System.currentTimeMillis());
        return Result.success(token);
    }

    /**
     * 商家入驻注册
     */
    @PostMapping("/merchantRegister")
    @Transactional(rollbackFor = Exception.class)
    public Result merchantRegister(@RequestBody MerchantRegisterVO registerVO) {
        Result captchaResult = validateCaptcha(registerVO.getCaptcha(), registerVO.getCaptchaKey());
        if (captchaResult != null) {
            return captchaResult;
        }
        if (StrUtil.isBlank(registerVO.getUsername())) {
            return Result.error("用户名不能为空");
        }
        if (registerVO.getUsername().trim().length() < 4 || registerVO.getUsername().trim().length() > 20) {
            return Result.error("用户名长度应为 4-20 个字符");
        }
        if (StrUtil.isBlank(registerVO.getPassword())) {
            return Result.error("密码不能为空");
        }
        if (StrUtil.isBlank(registerVO.getShopName())) {
            return Result.error("店铺名称不能为空");
        }
        if (StrUtil.isBlank(registerVO.getContactPhone())) {
            return Result.error("联系电话不能为空");
        }
        if (!PHONE_PATTERN.matcher(registerVO.getContactPhone().trim()).matches()) {
            return Result.error("联系电话格式不正确");
        }
        if (StrUtil.isNotBlank(registerVO.getPhone()) && !PHONE_PATTERN.matcher(registerVO.getPhone().trim()).matches()) {
            return Result.error("手机号格式不正确");
        }
        if (StrUtil.isNotBlank(registerVO.getEmail()) && !EMAIL_PATTERN.matcher(registerVO.getEmail().trim()).matches()) {
            return Result.error("邮箱格式不正确");
        }
        if (StrUtil.isNotBlank(registerVO.getContactEmail()) && !EMAIL_PATTERN.matcher(registerVO.getContactEmail().trim()).matches()) {
            return Result.error("联系邮箱格式不正确");
        }
        if (StrUtil.isBlank(registerVO.getLegalPerson())) {
            return Result.error("法人姓名不能为空");
        }
        if (StrUtil.isBlank(registerVO.getAddress())) {
            return Result.error("店铺地址不能为空");
        }
        if (StrUtil.isBlank(registerVO.getBusinessLicense())) {
            return Result.error("请上传营业执照");
        }
        if (StrUtil.isBlank(registerVO.getIdCardFront()) || StrUtil.isBlank(registerVO.getIdCardBack())) {
            return Result.error("请上传法人身份证正反面照片");
        }

        String username = registerVO.getUsername().trim();
        LambdaQueryWrapper<SysUser> usernameQuery = new LambdaQueryWrapper<>();
        usernameQuery.eq(SysUser::getUsername, username);
        if (sysUserService.count(usernameQuery) > 0) {
            return Result.error("用户名已存在，请更换后重试");
        }

        LocalDateTime now = LocalDateTime.now();

        SysUser sysUser = new SysUser();
        sysUser.setUsername(username);
        sysUser.setPassword(registerVO.getPassword());
        sysUser.setRoleType("merchant");
        sysUser.setNickname(StrUtil.isNotBlank(registerVO.getNickname()) ? registerVO.getNickname().trim() : registerVO.getLegalPerson().trim());
        sysUser.setPhone(StrUtil.isNotBlank(registerVO.getPhone()) ? registerVO.getPhone().trim() : registerVO.getContactPhone().trim());
        sysUser.setEmail(StrUtil.isNotBlank(registerVO.getEmail()) ? registerVO.getEmail().trim() : registerVO.getContactEmail());
        sysUser.setStatus(1);
        sysUser.setCreateTime(now);
        sysUserService.save(sysUser);

        ShopInfo shopInfo = new ShopInfo();
        shopInfo.setUserId(sysUser.getId());
        shopInfo.setShopName(registerVO.getShopName().trim());
        shopInfo.setLogo(registerVO.getLogo());
        shopInfo.setShopCover(registerVO.getShopCover());
        shopInfo.setDescription(registerVO.getDescription());
        shopInfo.setContactPhone(registerVO.getContactPhone().trim());
        shopInfo.setContactEmail(registerVO.getContactEmail());
        shopInfo.setAddress(registerVO.getAddress().trim());
        shopInfo.setLegalPerson(registerVO.getLegalPerson().trim());
        shopInfo.setBusinessScope(registerVO.getBusinessScope());
        shopInfo.setBusinessLicense(registerVO.getBusinessLicense());
        shopInfo.setIdCardFront(registerVO.getIdCardFront());
        shopInfo.setIdCardBack(registerVO.getIdCardBack());
        shopInfo.setStatus(0);
        shopInfo.setCreateTime(now);
        shopInfoService.save(shopInfo);

        SysUser updateUser = new SysUser();
        updateUser.setId(sysUser.getId());
        updateUser.setShopId(shopInfo.getId());
        sysUserService.updateById(updateUser);

        return Result.success("入驻申请已提交，请等待平台审核通过后再登录", null);
    }

    /**
     * 获取用户信息
     */
    @GetMapping("/info")
    public Result info(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (StrUtil.isEmpty(authorization)) {
            return Result.error(401, "尚未登录~");
        }
        Long startTime = TOKEN_CACHE_MAP.get(authorization);
        if (startTime == null) {
            return Result.error(401, "登录状态已过期~");
        }
        // 过期时间为 24 小时
        if (System.currentTimeMillis() - startTime > (1000 * 60 * 60 * 24)) {
            return Result.error(401, "登录状态已过期~");
        }
        boolean verifiedToken = jwtUtil.verifyToken(authorization);
        if (!verifiedToken) {
            return Result.error(401, "登录状态已过期~");
        }
        LoginUser loginUser = jwtUtil.parseToken(authorization, LoginUser.class);
        SysUser sysUser = sysUserService.getById(loginUser.getId());
        LoginUser loginUserNew = new LoginUser();
        loginUserNew.setId(sysUser.getId());
        loginUserNew.setName(sysUser.getNickname());
        loginUserNew.setAvatar(StrUtil.isNotEmpty(sysUser.getAvatar()) ? sysUser.getAvatar() : "https://code-graden-server-dev.oss-cn-beijing.aliyuncs.com/2022-05-20/1ef4592a-ff86-424a-845a-260a58a550a4_logo.jpg");
        loginUserNew.setIntroduction("I am a super administrator");
        loginUserNew.setRole(String.valueOf(sysUser.getRoleType()));
        if ("merchant".equals(sysUser.getRoleType())) {
            ShopInfo shopInfo = null;
            if (sysUser.getShopId() != null) {
                shopInfo = shopInfoService.getById(sysUser.getShopId());
            }
            if (shopInfo == null) {
                LambdaQueryWrapper<ShopInfo> shopQuery = new LambdaQueryWrapper<>();
                shopQuery.eq(ShopInfo::getUserId, sysUser.getId()).last("LIMIT 1");
                shopInfo = shopInfoService.getOne(shopQuery);
            }
            if (shopInfo != null) {
                loginUserNew.setShopId(shopInfo.getId());
            }
        }
        return Result.success(loginUserNew);
    }

    /**
     * 退出登录
     */
    @GetMapping("/logout")
    public Result logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (StrUtil.isNotEmpty(token)) {
            TOKEN_CACHE_MAP.remove(token);
            jwtUtil.expireTokenImmediately(token);
        }
        return Result.success("退出登录成功");
    }

    /**
     * 根据用户编号获取用户信息
     *
     * @param id 用户编号
     * @return 用户信息
     */
    @GetMapping("/getUserInfoById")
    public Result getUserInfoById(@RequestParam("id") Integer id) {
        return Result.success(sysUserService.getById(id));
    }

    /**
     * 修改个人信息
     *
     * @param user 用户实体
     * @return 结果
     */
    @PostMapping("/updateUserInfo")
    public Result updateUserInfo(@RequestBody SysUser user) {
        sysUserService.updateById(user);
        return Result.success("修改成功");
    }

    /**
     * 修改密码
     *
     * @param updatePasswordDTO 修改密码参数
     * @return 结果
     */
    @PostMapping("/updatePassword")
    public Result updatePassword(@RequestBody UpdatePasswordDTO updatePasswordDTO) {
        SysUser user = sysUserService.getById(updatePasswordDTO.getId());
        if (user == null) {
            return Result.error("修改失败，用户信息不存在~");
        }
        if (!updatePasswordDTO.getOldPassword().equals(sha256(user.getPassword()))) {
            return Result.error("修改失败，旧密码不一致~");
        }
        if (updatePasswordDTO.getNewPassword().equals(user.getPassword())) {
            return Result.error("修改失败，新密码与旧密码一致~");
        }
        SysUser updateUser = new SysUser();
        updateUser.setId(updatePasswordDTO.getId());
        updateUser.setPassword(updatePasswordDTO.getNewPassword());
        sysUserService.updateById(updateUser);
        return Result.success("修改成功~");
    }

    /**
     * 校验验证码
     */
    private Result validateCaptcha(String captcha, String captchaKey) {
        if (!checkCaptcha) {
            return null;
        }
        if (!StringUtils.hasLength(captcha)) {
            return Result.error("验证码不能为空");
        }
        Map<String, Object> captchaInfo = CaptchaController.CAPTCHA_CACHE_MAP.get(captchaKey);
        if (captchaInfo == null) {
            return Result.error("验证码不存在");
        }
        String code = (String) captchaInfo.get("code");
        long timestamp = (long) captchaInfo.get("timestamp");
        if (System.currentTimeMillis() - timestamp > CaptchaController.EXPIRATION_TIME) {
            CaptchaController.CAPTCHA_CACHE_MAP.remove(captchaKey);
            return Result.error("验证码已过期");
        }
        if (!captcha.equalsIgnoreCase(code)) {
            return Result.error("验证码错误");
        }
        CaptchaController.CAPTCHA_CACHE_MAP.remove(captchaKey);
        return null;
    }

    /**
     * 校验商家店铺审核状态
     */
    private Result validateMerchantShop(SysUser sysUser) {
        ShopInfo shopInfo = null;
        if (sysUser.getShopId() != null) {
            shopInfo = shopInfoService.getById(sysUser.getShopId());
        }
        if (shopInfo == null) {
            LambdaQueryWrapper<ShopInfo> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ShopInfo::getUserId, sysUser.getId());
            shopInfo = shopInfoService.getOne(queryWrapper);
        }
        if (shopInfo == null) {
            return Result.error("店铺信息不存在，请联系平台管理员");
        }
        if (shopInfo.getStatus() == null || shopInfo.getStatus() == 0) {
            return Result.error("店铺审核中，请耐心等待平台审核通过后再登录");
        }
        if (shopInfo.getStatus() == 2) {
            String reason = StrUtil.isNotBlank(shopInfo.getRejectReason()) ? shopInfo.getRejectReason() : "请联系平台管理员了解详情";
            return Result.error("店铺审核未通过：" + reason);
        }
        return null;
    }

    /**
     * SHA-256 加密（与前端 encryptPassword 一致，用于登录/改密比对）
     */
    private String sha256(String input) {
        try {
            String newInput = secret + input;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(newInput.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    @Data
    static class UpdatePasswordDTO {

        private String oldPassword;

        private String newPassword;

        private Long id;
    }

    /**
     * 登录用户信息
     */
    @Data
    static class LoginUser {

        private Long id;

        private String name;

        private String avatar;

        private String introduction;

        private String role;

        private Long shopId;
    }

}
