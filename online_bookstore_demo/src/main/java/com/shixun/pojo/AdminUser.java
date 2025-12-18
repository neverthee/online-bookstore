package com.shixun.pojo;

import lombok.Data;

/**
 * 管理员用户实体类
 */
@Data
public class AdminUser {
    private String adminId;        // 管理员唯一编号
    private String loginName;      // 管理员登录账号
    private String loginPassword;  // 登录密码
    private String realName;       // 管理员真实姓名
    private String role;           // 角色

    // 权限判断方法
    public boolean hasStockManagePermission() {
        return "库存管理员".equals(role) || "系统管理员".equals(role);
    }

    public boolean hasPurchasePermission() {
        return "采购员".equals(role) || "系统管理员".equals(role);
    }

    public boolean hasFinancePermission() {
        return "财务人员".equals(role) || "系统管理员".equals(role);
    }

    public boolean hasSystemAdminPermission() {
        return "系统管理员".equals(role);
    }

    // 获取角色描述
    public String getRoleDescription() {
        switch(role) {
            case "库存管理员": return "负责图书库存管理";
            case "采购员": return "负责图书采购";
            case "营业员": return "负责销售业务";
            case "财务人员": return "负责财务管理";
            case "系统管理员": return "负责系统管理";
            default: return "普通管理员";
        }
    }
}