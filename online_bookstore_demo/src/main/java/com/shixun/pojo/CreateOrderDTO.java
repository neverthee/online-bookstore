package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单请求DTO
 */
@Data
public class CreateOrderDTO {
    private String shipAddress;      // 收货地址
    private String receiverName;     // 收货人姓名
    private String receiverPhone;    // 收货人电话
    private List<OrderItemDTO> items; // 订单明细数组

    /**
     * 订单明细DTO
     */
    @Data
    public static class OrderItemDTO {
        private String bookId;       // 书号
        private Integer qty;         // 订书数量
        private BigDecimal price;    // 单价（金额）
    }
}

