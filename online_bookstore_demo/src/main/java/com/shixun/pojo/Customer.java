package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 顾客用户实体类
 */
@Data
public class Customer {
    private String customerId;       // 顾客唯一编号
    private String loginName;        // 顾客登录账号
    private String loginPassword;    // 登录密码
    private String customerName;     // 顾客姓名/名称
    private String address;          // 默认收货地址
    private String phone;            // 联系电话
    private LocalDateTime registerDate; // 注册时间
    private BigDecimal balance;      // 账户余额
    private BigDecimal totalAmount;  // 累计购书金额
    private Integer creditLevelId;   // 当前信用等级编号

    // 关联对象
    private CreditLevel creditLevel; // 信用等级信息

    // 辅助方法：是否可以透支
    public boolean canOverdraft() {
        return creditLevel != null && creditLevel.getAllowOverdraft();
    }

    // 辅助方法：最大可消费金额
    public BigDecimal getMaxConsumeAmount() {
        if (canOverdraft()) {
            return balance.add(creditLevel.getOverdraftLimit());
        }
        return balance;
    }

    // 辅助方法：是否VIP客户
    public boolean isVIP() {
        return creditLevelId != null && creditLevelId >= 3;
    }
}