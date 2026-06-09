package com.dessert.mall.pay.thirdparty;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.dessert.mall.pay.common.PayBizException;
import com.dessert.mall.pay.common.PaymentConstants;
import com.dessert.mall.pay.config.ThirdPayConfig;
import com.dessert.mall.pay.dto.PayRequest;
import com.dessert.mall.pay.dto.PayResultDTO;
import com.dessert.mall.pay.dto.ThirdPartyPrepayRequest;
import com.dessert.mall.pay.event.PayCreateFailedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 统一第三方支付平台 HTTP 客户端。
 * <p>负责调用 {@code POST /pay/create}，携带 {@code X-App-Id}、{@code X-Api-Key} 请求头，并解析统一响应格式。
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class ThirdPartyPayClient {

    /** 第三方支付平台配置 */
    private final ThirdPayConfig thirdPayConfig;

    /** 支付创建失败事件发布器 */
    private final ApplicationEventPublisher eventPublisher;

    /** 支付宝支付成功后的浏览器跳转地址（配置项 ali.pay.return-url） */
    @Value("${ali.pay.return-url:}")
    private String alipayReturnUrl;

    /**
     * 向第三方支付平台发起预下单。
     *
     * @param req 本商城支付请求
     * @return 预下单结果（订单号 + 支付链接/表单）
     */
    public PayResultDTO prepay(PayRequest req) {
        validateConfig();

        ThirdPartyPrepayRequest body = new ThirdPartyPrepayRequest();
        body.setAppId(thirdPayConfig.getAppId());
        body.setBizOrderNo(req.getOrderNo());
        body.setAmount(req.getAmount());
        body.setChannel(req.getChannel());
        body.setNotifyUrl(thirdPayConfig.getNotifyUrl());
        body.setSubject(StrUtil.blankToDefault(req.getSubject(), PaymentConstants.DEFAULT_SUBJECT));
        body.setPayMethod(StringUtils.hasText(req.getPayMethod()) ? req.getPayMethod() : "PC");
        if (req.getChannel() == PaymentConstants.CHANNEL_ALIPAY) {
            if (!StringUtils.hasText(alipayReturnUrl)) {
                throw new PayBizException("ali.pay.return_url 未配置");
            }
            body.setReturnUrl(alipayReturnUrl);
        }

        String requestJson = JSONUtil.toJsonStr(body);
        log.info("[支付][第三方] 预下单 url={} body={}", thirdPayConfig.getPrepayUrl(), requestJson);

        HttpResponse response;
        try {
            response = HttpRequest.post(thirdPayConfig.getPrepayUrl())
                    .header("Content-Type", "application/json")
                    .header("X-App-Id", thirdPayConfig.getAppId())
                    .header("X-Api-Key", thirdPayConfig.getApiKey())
                    .body(requestJson)
                    .timeout(15000)
                    .execute();
        } catch (Exception e) {
            log.error("[支付][第三方] 请求失败", e);
            throw new PayBizException("第三方支付请求失败: " + e.getMessage());
        }

        String responseBody = response.body();
        log.info("[支付][第三方] 响应 status={} body={}", response.getStatus(), responseBody);
        return parsePrepayResponse(responseBody, req.getOrderNo());
    }

    /**
     * 向第三方支付平台重新拉起支付（待支付订单再次支付）。
     *
     * @param payOrderNo      商户订单号
     * @param payStrategyCode 支付策略 Bean 名
     * @return 拉起支付结果（订单号 + 支付链接/表单）
     * @see ThirdPayConfig#getAppId() 作为请求入参 {@code appId} 传递
     */
    public PayResultDTO repay(String payOrderNo, String payStrategyCode) {
        validateRepayConfig();
        log.info("[支付][第三方] 重新拉起 url={} appId={} payOrderNo={} payStrategyCode={}",
                thirdPayConfig.getRepayUrl(), thirdPayConfig.getAppId(), payOrderNo, payStrategyCode);

        HttpResponse response;
        try {
            response = HttpRequest.get(thirdPayConfig.getRepayUrl())
                    .header("X-App-Id", thirdPayConfig.getAppId())
                    .header("X-Api-Key", thirdPayConfig.getApiKey())
                    .form("appId", thirdPayConfig.getAppId())
                    .form("payOrderNo", payOrderNo)
                    .form("payStrategyCode", payStrategyCode)
                    .timeout(15000)
                    .execute();
        } catch (Exception e) {
            log.error("[支付][第三方] 重新拉起请求失败", e);
            throw new PayBizException("第三方支付重新拉起失败: " + e.getMessage());
        }

        String responseBody = response.body();
        log.info("[支付][第三方] 重新拉起响应 status={} body={}", response.getStatus(), responseBody);
        return parseRepayResponse(responseBody, payOrderNo);
    }

    /**
     * 解析预下单响应；失败时发布 {@link PayCreateFailedEvent} 并抛出业务异常。
     */
    private PayResultDTO parsePrepayResponse(String responseBody, String bizOrderNo) {
        return parseResponse(responseBody, bizOrderNo, true);
    }

    /**
     * 解析重新拉起支付响应；失败时不发布创建失败事件。
     */
    private PayResultDTO parseRepayResponse(String responseBody, String bizOrderNo) {
        return parseResponse(responseBody, bizOrderNo, false);
    }

    /**
     * 解析第三方统一响应。
     * <p>成功：{@code {"code":0,"data":{"payUrl":"..."}}}；
     * 失败：{@code {"code":400,"msg":"...","data":"商户订单号"}}。
     */
    private PayResultDTO parseResponse(String responseBody, String bizOrderNo, boolean publishCreateFailedEvent) {
        if (!StringUtils.hasText(responseBody) || !JSONUtil.isTypeJSON(responseBody)) {
            throw new PayBizException("第三方支付响应格式错误");
        }
        JSONObject root = JSONUtil.parseObj(responseBody);
        if (root.containsKey("code") && root.getInt("code") != 0) {
            String message = StrUtil.blankToDefault(root.getStr("msg"), "第三方支付失败");
            String failedOrderNo = extractBizOrderNoFromFailure(root.get("data"), bizOrderNo);
            if (publishCreateFailedEvent && StringUtils.hasText(failedOrderNo)) {
                eventPublisher.publishEvent(new PayCreateFailedEvent(this, failedOrderNo, message));
                log.info("[支付][第三方] 已发布支付创建失败事件 orderNo={}", failedOrderNo);
            }
            throw new PayBizException(message);
        }

        Object dataObj = root.get("data");
        if (dataObj == null) {
            throw new PayBizException("第三方支付响应缺少 data");
        }
        JSONObject data = dataObj instanceof JSONObject ? (JSONObject) dataObj : JSONUtil.parseObj(dataObj);

        String payUrl = data.getStr("payUrl");
        if (!StringUtils.hasText(payUrl)) {
            throw new PayBizException("第三方支付未返回 payUrl");
        }
        return new PayResultDTO(bizOrderNo, payUrl);
    }

    /**
     * 从失败响应的 {@code data} 中提取我方商户订单号。
     */
    private static String extractBizOrderNoFromFailure(Object data, String fallbackOrderNo) {
        if (data == null) {
            return fallbackOrderNo;
        }
        if (data instanceof CharSequence) {
            return data.toString().trim();
        }
        if (data instanceof JSONObject) {
            JSONObject obj = (JSONObject) data;
            String orderNo = StrUtil.firstNonBlank(
                    obj.getStr("bizOrderNo"), obj.getStr("orderNo"), obj.getStr("payOrderNo"));
            return StringUtils.hasText(orderNo) ? orderNo : fallbackOrderNo;
        }
        String text = String.valueOf(data).trim();
        return StringUtils.hasText(text) ? text : fallbackOrderNo;
    }

    /**
     * 校验第三方支付必要配置项是否已填写。
     */
    private void validateConfig() {
        if (!StringUtils.hasText(thirdPayConfig.getPrepayUrl())) {
            throw new PayBizException("third-pay.prepay-url 未配置");
        }
        if (!StringUtils.hasText(thirdPayConfig.getAppId())) {
            throw new PayBizException("third-pay.app-id 未配置");
        }
        if (!StringUtils.hasText(thirdPayConfig.getApiKey())) {
            throw new PayBizException("third-pay.api-key 未配置");
        }
        if (!StringUtils.hasText(thirdPayConfig.getNotifyUrl())) {
            throw new PayBizException("third-pay.notify-url 未配置");
        }
    }

    private void validateRepayConfig() {
        if (!StringUtils.hasText(thirdPayConfig.getRepayUrl())) {
            throw new PayBizException("third-pay.repay-url 未配置");
        }
        if (!StringUtils.hasText(thirdPayConfig.getAppId())) {
            throw new PayBizException("third-pay.app-id 未配置");
        }
        if (!StringUtils.hasText(thirdPayConfig.getApiKey())) {
            throw new PayBizException("third-pay.api-key 未配置");
        }
    }
}
