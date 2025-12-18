package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单明细表实体类
 */
@Data
public class OrderItem {
    private String orderId;        // 订单号
    private Integer itemId;        // 明细行号
    private String bookId;         // 书号
    private Integer itemQty;       // 订购数量
    private BigDecimal itemPrice;  // 成交单价
    private BigDecimal itemDiscount; // 明细折扣金额
    private BigDecimal itemAmount; // 行金额

    // 关联对象
    private Book book;             // 图书信息
    private Order order;           // 订单信息

    // 辅助方法：计算单本价格
    public BigDecimal getUnitPriceAfterDiscount() {
        if (itemQty == 0) {
            return BigDecimal.ZERO;
        }
        return itemAmount.divide(BigDecimal.valueOf(itemQty), 2, BigDecimal.ROUND_HALF_UP);
    }

    // 辅助方法：获取折扣率
    public BigDecimal getDiscountRate() {
        if (itemPrice.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ONE;
        }
        BigDecimal totalPrice = itemPrice.multiply(BigDecimal.valueOf(itemQty));
        return BigDecimal.ONE.subtract(itemDiscount.divide(totalPrice, 2, BigDecimal.ROUND_HALF_UP));
    }
}