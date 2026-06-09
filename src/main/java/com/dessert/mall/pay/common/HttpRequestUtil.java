package com.dessert.mall.pay.common;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * HTTP 请求工具类（支付通知报文读取等）。
 */
public final class HttpRequestUtil {

    private HttpRequestUtil() {
    }

    /**
     * 读取请求体原文（UTF-8）。
     * <p>用于微信等以 JSON 报文推送异步通知的渠道；注意 InputStream 只能读一次。
     *
     * @param request Servlet 请求
     * @return 请求体字符串
     * @throws IOException 读取失败时抛出
     */
    public static String readBody(HttpServletRequest request) throws IOException {
        return StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
    }

    /**
     * 解析客户端真实 IP（兼容反向代理）。
     *
     * @param request Servlet 请求
     * @return 客户端 IP
     */
    public static String resolveClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            int idx = ip.indexOf(',');
            return idx > 0 ? ip.substring(0, idx).trim() : ip.trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (ip != null && !ip.isEmpty() && !"unknown".equalsIgnoreCase(ip)) {
            return ip;
        }
        return request.getRemoteAddr();
    }
}
