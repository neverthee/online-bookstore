package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单主表实体类
 */
@Data
public class Order {
    private String orderId;           // 订单号
    private String customerId;        // 下单顾客编号
    private LocalDateTime orderDate;  // 订货日期时间
    private String shipAddress;       // 发货地址
    private String receiverName;      // 收货人姓名
    private String receiverPhone;     // 收货人联系电话
    private BigDecimal orderAmount;   // 订单总金额（未折扣）
    private BigDecimal orderDiscount; // 订单总折扣金额
    private BigDecimal orderNetAmount;// 订单应付金额
    private String orderStatus;       // 订单状态
    private String payStatus;         // 支付状态
    private String remark;            // 订单备注

    // 关联对象
    private Customer customer;        // 顾客信息
    private List<OrderItem> items;    // 订单明细列表

    // 状态常量
    public static final String STATUS_NEW = "新建";
    public static final String STATUS_AUDIT = "审核";
    public static final String STATUS_SHIPPING = "发货中";
    public static final String STATUS_COMPLETED = "完成";
    public static final String STATUS_CANCELLED = "取消";

    public static final String PAY_STATUS_UNPAID = "未支付";
    public static final String PAY_STATUS_PARTIAL = "部分支付";
    public static final String PAY_STATUS_PAID = "已支付";

    // 辅助方法：检查状态
    public boolean isNew() {
        return STATUS_NEW.equals(orderStatus);
    }

    public boolean canBeCancelled() {
        return STATUS_NEW.equals(orderStatus) || STATUS_AUDIT.equals(orderStatus);
    }

    public boolean isCompleted() {
        return STATUS_COMPLETED.equals(orderStatus);
    }

    // 获取订单状态描述
    public String getStatusDescription() {
        switch(orderStatus) {
            case STATUS_NEW: return "等待处理";
            case STATUS_AUDIT: return "审核中";
            case STATUS_SHIPPING: return "发货中";
            case STATUS_COMPLETED: return "已完成";
            case STATUS_CANCELLED: return "已取消";
            default: return "未知状态";
        }
    }

    // 计算折扣率
    public BigDecimal getDiscountRate() {
        if (orderAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ONE;
        }
        return BigDecimal.ONE.subtract(orderDiscount.divide(orderAmount, 2, BigDecimal.ROUND_HALF_UP));
    }
}