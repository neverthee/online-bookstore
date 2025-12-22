package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 订单明细VO（用于返回给前端）
 */
@Data
public class OrderItemVO {
    private Integer itemId;        // 明细行号
    private String bookId;         // 书号
    private String title;          // 书名
    private Integer qty;           // 订购数量
    private BigDecimal price;       // 单价
    private BigDecimal itemDiscount; // 明细折扣金额
    private BigDecimal itemAmount;  // 行金额

    /**
     * 从OrderItem转换为OrderItemVO
     */
    public static OrderItemVO fromOrderItem(OrderItem orderItem) {
        OrderItemVO vo = new OrderItemVO();
        vo.setItemId(orderItem.getItemId());
        vo.setBookId(orderItem.getBookId());
        vo.setQty(orderItem.getItemQty());
        vo.setPrice(orderItem.getItemPrice());
        vo.setItemDiscount(orderItem.getItemDiscount());
        vo.setItemAmount(orderItem.getItemAmount());
        
        // 从book对象中获取title
        if (orderItem.getBook() != null) {
            vo.setTitle(orderItem.getBook().getTitle());
        }
        
        return vo;
    }
}

