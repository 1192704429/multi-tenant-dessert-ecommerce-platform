package com.dessert.mall.pay.controller;

import cn.hutool.json.JSONUtil;
import com.dessert.mall.common.Result;
import com.dessert.mall.pay.common.HttpRequestUtil;
import com.dessert.mall.pay.common.PayBizException;
import com.dessert.mall.pay.dto.PayPrepayOrderRequest;
import com.dessert.mall.pay.dto.PayResponse;
import com.dessert.mall.pay.dto.PaySuccessNotifyRequest;
import com.dessert.mall.pay.service.PayService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付 HTTP 入口：拉起支付、接收渠道异步通知、接收第三方支付结果通知。
 */
@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
@Slf4j
public class PayController {

    /** 支付门面服务 */
    private final PayService payService;

    /**
     * 根据商户订单号拉起支付（待支付订单重新发起支付）。
     *
     * @param payOrderNo      商户订单号
     * @param payStrategyCode 支付策略 Bean 名：wxPcPay、wxH5Pay、aliPcPay、aliH5Pay
     * @param request         用于获取客户端 IP
     * @return 订单号及支付展示数据
     */
    @GetMapping("/repay")
    public Result repay(@RequestParam String payOrderNo,
                        @RequestParam String payStrategyCode,
                        HttpServletRequest request) {
        log.info("[支付][按订单号拉起] payOrderNo={} payStrategyCode={} ip={}",
                payOrderNo, payStrategyCode, HttpRequestUtil.resolveClientIp(request));
        PayResponse resp = payService.repayByOrderNo(
                payOrderNo, payStrategyCode, HttpRequestUtil.resolveClientIp(request));
        log.info("[支付][按订单号拉起] 成功 payOrderNo={}", payOrderNo);
        return Result.success(resp);
    }

    /**
     * 已有待支付订单首次预下单（购物车结算创建订单后拉起支付）。
     *
     * @param req         订单号、支付渠道、支付方式
     * @param httpRequest 用于获取客户端 IP
     * @return 订单号及支付展示数据
     */
    @PostMapping("/prepay-order")
    public Result prepayOrder(@RequestBody PayPrepayOrderRequest req, HttpServletRequest httpRequest) {
        String ip = HttpRequestUtil.resolveClientIp(httpRequest);
        log.info("[支付][订单预下单] 入参 req={} ip={}", JSONUtil.toJsonStr(req), ip);
        PayResponse resp = payService.prepayByOrderNo(
                req.getOrderNo(), req.getChannel(), req.getPayMethod(), ip);
        log.info("[支付][订单预下单] 成功 orderNo={}", resp.getOrderNo());
        return Result.success(resp);
    }

    /**
     * 微信/支付宝渠道异步通知入口。
     *
     * @param request  渠道回调 HTTP 请求
     * @param strategy 策略 Bean 名：wxPcPay、wxH5Pay、aliPcPay、aliH5Pay
     * @return 渠道要求的应答正文（非 Result 包装）
     */
    @PostMapping("/notify/{strategy}")
    public String notify(HttpServletRequest request, @PathVariable String strategy) {
        log.info("[支付][渠道通知] strategy={} ip={} params={} wechatHeaders={}",
                strategy, request.getRemoteAddr(), collectParams(request), collectWechatHeaders(request));
        String resp = payService.handleNotify(request, strategy);
        log.info("[支付][渠道通知] strategy={} 应答={}", strategy, resp);
        return resp;
    }

    /**
     * 统一第三方支付平台支付结果通知入口。
     *
     * @param req 订单号、是否支付成功
     * @return 固定返回 {@code success} 表示已接收
     */
    @PostMapping("/result-notify")
    public String resultNotify(@RequestBody PaySuccessNotifyRequest req) {
        log.info("[支付][结果通知] 入参 req={}", JSONUtil.toJsonStr(req));
        if (req == null || req.getPaySuccess() == null) {
            throw new PayBizException("paySuccess不能为空");
        }
        payService.handleThirdPartyNotify(req.getOrderNo(), req.getPaySuccess());
        log.info("[支付][结果通知] 处理完成 orderNo={} paySuccess={}", req.getOrderNo(), req.getPaySuccess());
        return "success";
    }

    /**
     * 收集请求表单参数（支付宝等渠道使用），用于日志，不消费 request body。
     *
     * @param request HTTP 请求
     * @return 参数名 → 参数值
     */
    private static Map<String, String> collectParams(HttpServletRequest request) {
        Enumeration<String> names = request.getParameterNames();
        if (!names.hasMoreElements()) {
            return Collections.emptyMap();
        }
        Map<String, String> params = new HashMap<>();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            params.put(name, request.getParameter(name));
        }
        return params;
    }

    /**
     * 收集微信支付验签相关请求头，用于日志。
     *
     * @param request HTTP 请求
     * @return 微信通知头（无则返回空 Map）
     */
    private static Map<String, String> collectWechatHeaders(HttpServletRequest request) {
        Map<String, String> headers = new HashMap<>(4);
        putHeaderIfPresent(request, headers, "Wechatpay-Serial");
        putHeaderIfPresent(request, headers, "Wechatpay-Nonce");
        putHeaderIfPresent(request, headers, "Wechatpay-Signature");
        putHeaderIfPresent(request, headers, "Wechatpay-Timestamp");
        return headers.isEmpty() ? Collections.emptyMap() : headers;
    }

    /**
     * 若请求头存在则写入 Map。
     *
     * @param request HTTP 请求
     * @param headers 目标 Map
     * @param name    请求头名称
     */
    private static void putHeaderIfPresent(HttpServletRequest request, Map<String, String> headers, String name) {
        String value = request.getHeader(name);
        if (value != null) {
            headers.put(name, value);
        }
    }
}
