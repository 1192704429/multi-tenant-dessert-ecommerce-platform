package com.dessert.mall.basic.controller;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.dessert.mall.common.ClientScopeHelper;
import com.dessert.mall.common.Result;
import com.dessert.mall.module.user_info.entity.UserInfo;
import com.dessert.mall.module.user_info.service.UserInfoService;
import com.dessert.mall.util.JwtUtil;
import com.dessert.mall.vo.ClientLoginUserVO;
import com.dessert.mall.vo.ClientRegisterVO;
import com.dessert.mall.vo.LoginVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * C 端用户认证
 */
@RestController
@RequestMapping("/client")
public class ClientAuthController {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^1\\d{10}$");

    @Value("${spring.application.name}")
    private String secret;

    @Autowired
    private JwtUtil<ClientLoginUserVO> jwtUtil;

    @Autowired
    private UserInfoService userInfoService;

    @Autowired
    private ClientScopeHelper clientScopeHelper;

    @PostMapping("/login")
    public Result login(@RequestBody LoginVO loginVO) {
        if (StrUtil.isBlank(loginVO.getUsername())) {
            return Result.error("用户名不能为空");
        }
        if (StrUtil.isBlank(loginVO.getPassword())) {
            return Result.error("密码不能为空");
        }
        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserInfo::getUsername, loginVO.getUsername().trim());
        UserInfo user = userInfoService.getOne(wrapper);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (!matchPassword(loginVO.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        ClientLoginUserVO loginUser = buildLoginUser(user);
        String token = clientScopeHelper.createAndCacheToken(loginUser);
        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        return Result.success(data);
    }

    @PostMapping("/register")
    public Result register(@RequestBody ClientRegisterVO registerVO) {
        if (StrUtil.isBlank(registerVO.getUsername())) {
            return Result.error("用户名不能为空");
        }
        if (registerVO.getUsername().trim().length() < 4) {
            return Result.error("用户名至少4位");
        }
        if (StrUtil.isBlank(registerVO.getPassword())) {
            return Result.error("密码不能为空");
        }
        if (StrUtil.isNotBlank(registerVO.getPhone()) && !PHONE_PATTERN.matcher(registerVO.getPhone().trim()).matches()) {
            return Result.error("手机号格式不正确");
        }
        LambdaQueryWrapper<UserInfo> exists = new LambdaQueryWrapper<>();
        exists.eq(UserInfo::getUsername, registerVO.getUsername().trim());
        if (userInfoService.count(exists) > 0) {
            return Result.error("用户名已存在");
        }
        UserInfo user = new UserInfo();
        user.setUsername(registerVO.getUsername().trim());
        user.setPassword(registerVO.getPassword());
        user.setNickname(StrUtil.isNotBlank(registerVO.getNickname()) ? registerVO.getNickname().trim() : registerVO.getUsername().trim());
        user.setPhone(StrUtil.blankToDefault(registerVO.getPhone(), "").trim());
        user.setGender(0);
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        userInfoService.save(user);
        return Result.success("注册成功", null);
    }

    @GetMapping("/user/info")
    public Result info(HttpServletRequest request) {
        ClientLoginUserVO loginUser = clientScopeHelper.getLoginUser(request);
        if (loginUser == null) {
            return Result.error(401, "登录状态已过期");
        }
        UserInfo user = userInfoService.getById(loginUser.getId());
        if (user == null) {
            return Result.error(401, "用户不存在");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("username", user.getUsername());
        data.put("name", user.getNickname());
        data.put("avatar", StrUtil.blankToDefault(user.getAvatar(), ""));
        data.put("phone", user.getPhone());
        data.put("email", user.getEmail());
        return Result.success(data);
    }

    @PostMapping("/user/update")
    public Result update(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = clientScopeHelper.resolveUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        UserInfo user = userInfoService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        if (StrUtil.isNotBlank(body.get("username"))) {
            user.setUsername(body.get("username").trim());
        }
        if (StrUtil.isNotBlank(body.get("name"))) {
            user.setNickname(body.get("name").trim());
        }
        if (body.containsKey("avatar")) {
            user.setAvatar(StrUtil.blankToDefault(body.get("avatar"), "").trim());
        }
        userInfoService.updateById(user);
        return Result.success("更新成功", null);
    }

    @PostMapping("/user/password")
    public Result updatePassword(@RequestBody Map<String, String> body, HttpServletRequest request) {
        Long userId = clientScopeHelper.resolveUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        UserInfo user = userInfoService.getById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        String oldPassword = body.get("oldPassword");
        String newPassword = body.get("newPassword");
        if (StrUtil.isBlank(oldPassword) || StrUtil.isBlank(newPassword)) {
            return Result.error("密码不能为空");
        }
        if (!matchPassword(oldPassword, user.getPassword())) {
            return Result.error("原密码错误");
        }
        user.setPassword(newPassword);
        userInfoService.updateById(user);
        return Result.success("密码修改成功", null);
    }

    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        clientScopeHelper.removeToken(token);
        return Result.success("退出成功");
    }

    private ClientLoginUserVO buildLoginUser(UserInfo user) {
        ClientLoginUserVO loginUser = new ClientLoginUserVO();
        loginUser.setId(user.getId());
        loginUser.setUsername(user.getUsername());
        loginUser.setName(user.getNickname());
        loginUser.setAvatar(StrUtil.blankToDefault(user.getAvatar(), ""));
        loginUser.setRole("client");
        return loginUser;
    }

    /**
     * 密码比对：库内明文时用 sha256 后与前端密文比对；库内已是前端密文时直接比对
     */
    private boolean matchPassword(String inputPassword, String dbPassword) {
        if (StrUtil.isBlank(inputPassword) || StrUtil.isBlank(dbPassword)) {
            return false;
        }
        if (inputPassword.equals(sha256(dbPassword))) {
            return true;
        }
        return inputPassword.equals(dbPassword);
    }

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

}
