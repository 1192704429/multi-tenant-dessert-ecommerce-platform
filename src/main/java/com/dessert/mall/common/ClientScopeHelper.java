package com.dessert.mall.common;

import cn.hutool.core.util.StrUtil;
import com.dessert.mall.util.JwtUtil;
import com.dessert.mall.vo.ClientLoginUserVO;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * C 端用户数据范围与 Token 校验
 */
@Component
public class ClientScopeHelper {

    public static final Map<String, Long> CLIENT_TOKEN_CACHE = new ConcurrentHashMap<>();

    private static final long TOKEN_EXPIRE_MS = 1000L * 60 * 60 * 24;

    @Autowired
    private JwtUtil<ClientLoginUserVO> jwtUtil;

    public String createAndCacheToken(ClientLoginUserVO loginUser) {
        String token = jwtUtil.createToken(loginUser);
        CLIENT_TOKEN_CACHE.put(token, System.currentTimeMillis());
        return token;
    }

    public void removeToken(String token) {
        if (StrUtil.isNotBlank(token)) {
            CLIENT_TOKEN_CACHE.remove(token);
            jwtUtil.expireTokenImmediately(token);
        }
    }

    public boolean verifyClientToken(String token) {
        if (StrUtil.isBlank(token) || !jwtUtil.verifyToken(token)) {
            return false;
        }
        Long startTime = CLIENT_TOKEN_CACHE.get(token);
        if (startTime == null) {
            return false;
        }
        if (System.currentTimeMillis() - startTime > TOKEN_EXPIRE_MS) {
            CLIENT_TOKEN_CACHE.remove(token);
            return false;
        }
        ClientLoginUserVO loginUser = jwtUtil.parseToken(token, ClientLoginUserVO.class);
        return loginUser != null && "client".equals(loginUser.getRole());
    }

    public ClientLoginUserVO getLoginUser(HttpServletRequest request) {
        String token = resolveToken(request);
        if (!verifyClientToken(token)) {
            return null;
        }
        return jwtUtil.parseToken(token, ClientLoginUserVO.class);
    }

    public Long resolveUserId(HttpServletRequest request) {
        ClientLoginUserVO loginUser = getLoginUser(request);
        return loginUser != null ? loginUser.getId() : null;
    }

    public Result requireLogin(HttpServletRequest request) {
        if (resolveUserId(request) == null) {
            return Result.error(401, "请先登录");
        }
        return null;
    }

    private String resolveToken(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        return request.getHeader("Authorization");
    }

}
