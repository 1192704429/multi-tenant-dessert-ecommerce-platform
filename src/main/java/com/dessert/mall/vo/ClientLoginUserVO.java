package com.dessert.mall.vo;

import lombok.Data;

/**
 * C 端 JWT 用户信息
 */
@Data
public class ClientLoginUserVO {

    private Long id;

    private String name;

    private String avatar;

    private String role;

    private String username;

}
