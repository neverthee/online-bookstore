package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 供应商供书关系表实体类
 */
@Data
public class SupplierBook {
    private String supplierId;    // 供应商编号
    private String bookId;        // 书号
    private BigDecimal supplyPrice; // 供货价格
    private Integer leadTime;     // 供货周期（天）
    private Boolean inStockFlag;  // 是否现货

    // 关联对象
    private Supplier supplier;    // 供应商信息
    private Book book;            // 图书信息

    // 辅助方法：获取供货周期描述
    public String getLeadTimeDescription() {
        if (leadTime == null) return "未知";
        if (leadTime <= 0) return "即时";
        if (leadTime == 1) return "1天内";
        return leadTime + "天内";
    }

    // 辅助方法：是否为快速供货
    public boolean isFastSupply() {
        return leadTime != null && leadTime <= 3;
    }

    // 计算毛利率
    public BigDecimal calculateProfitMargin(BigDecimal salePrice) {
        if (supplyPrice == null || supplyPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return salePrice.subtract(supplyPrice).divide(supplyPrice, 4, BigDecimal.ROUND_HALF_UP);
    }
}