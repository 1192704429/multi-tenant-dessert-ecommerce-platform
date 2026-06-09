package com.dessert.mall.vo;

import lombok.Data;

/**
 * 商家入驻注册请求体
 */
@Data
public class MerchantRegisterVO {

    /** 登录用户名 */
    private String username;

    /** 登录密码（明文，入库保存） */
    private String password;

    /** 昵称 / 联系人 */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 店铺名称 */
    private String shopName;

    /** 店铺 LOGO */
    private String logo;

    /** 店铺封面 */
    private String shopCover;

    /** 店铺描述 */
    private String description;

    /** 联系电话 */
    private String contactPhone;

    /** 联系邮箱 */
    private String contactEmail;

    /** 店铺地址 */
    private String address;

    /** 法人姓名 */
    private String legalPerson;

    /** 经营范围 */
    private String businessScope;

    /** 营业执照 */
    private String businessLicense;

    /** 法人身份证正面 */
    private String idCardFront;

    /** 法人身份证反面 */
    private String idCardBack;

    /** 验证码 */
    private String captcha;

    /** 验证码 Key */
    private String captchaKey;

}
