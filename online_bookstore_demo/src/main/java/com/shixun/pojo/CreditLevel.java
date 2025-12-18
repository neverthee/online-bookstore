package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 信用等级实体类
 */
@Data
public class CreditLevel {
    private Integer creditLevelId;      // 信用等级编号（1–5）
    private String levelName;           // 等级名称（如"一类""二类"）
    private BigDecimal discountRate;    // 折扣率（如0.90表示9折）
    private Boolean allowOverdraft;     // 是否允许透支
    private BigDecimal overdraftLimit;  // 透支额度上限（允许透支时生效）

    // 辅助方法：计算折扣后的价格
    public BigDecimal calculateDiscountPrice(BigDecimal originalPrice) {
        return originalPrice.multiply(discountRate);
    }

    // 辅助方法：获取折扣描述
    public String getDiscountDescription() {
        return String.format("%.0f折", discountRate.multiply(BigDecimal.TEN));
    }
}