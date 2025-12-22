package com.shixun.pojo;

import lombok.Data;

/**
 * 顾客登录/注册请求 DTO
 * - 普通登录：只需要 loginName + password
 * - 首次登录且选择注册：额外传入 register=true、address、phone
 */
@Data
public class CustomerRegisterDTO {

    private String loginName;   // 登录名
    private String password;    // 密码

    // 以下字段仅在需要注册时使用
    private Boolean register;   // 是否在不存在时直接注册
    private String address;     // 收货地址
    private String phone;       // 联系电话
}


