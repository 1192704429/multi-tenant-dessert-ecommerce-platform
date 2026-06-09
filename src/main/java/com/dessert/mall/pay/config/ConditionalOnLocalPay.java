package com.dessert.mall.pay.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 仅在本地支付模式下加载（{@code openThirdPay=0} 或未配置）。
 * <p>标注在配置类、渠道策略 Bean 上；开启第三方支付时这些 Bean 不会注册。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@ConditionalOnProperty(name = "openThirdPay", havingValue = "0", matchIfMissing = true)
public @interface ConditionalOnLocalPay {
}
