package com.dessert.mall.vo;

import lombok.Data;

/**
 * JWT 登录用户信息
 */
@Data
public class LoginUserVO {

    private Long id;

    private String name;

    private String avatar;

    private String introduction;

    private String role;

    /** 商家关联店铺 ID（登录信息接口填充） */
    private Long shopId;

}
