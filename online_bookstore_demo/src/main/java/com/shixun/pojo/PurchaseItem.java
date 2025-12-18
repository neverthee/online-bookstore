package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 采购明细表实体类
 */
@Data
public class PurchaseItem {
    private String poid;          // 采购单号
    private Integer itemId;       // 明细行号
    private String bookId;        // 书号
    private Integer poQty;        // 采购数量
    private BigDecimal poPrice;   // 采购单价
    private String shortageId;    // 来源缺书记录号

    // 关联对象
    private PurchaseOrder purchaseOrder;  // 采购单信息
    private Book book;                    // 图书信息
    private Shortage shortage;            // 缺书记录（如果有）

    // 辅助方法：计算本行总金额
    public BigDecimal getTotalAmount() {
        if (poPrice == null || poQty == null) {
            return BigDecimal.ZERO;
        }
        return poPrice.multiply(BigDecimal.valueOf(poQty));
    }

    // 辅助方法：是否由缺书触发
    public boolean isTriggeredByShortage() {
        return shortageId != null && !shortageId.trim().isEmpty();
    }

    // 辅助方法：获取采购类型描述
    public String getPurchaseType() {
        if (isTriggeredByShortage()) {
            return "补货采购";
        } else {
            return "常规采购";
        }
    }
}