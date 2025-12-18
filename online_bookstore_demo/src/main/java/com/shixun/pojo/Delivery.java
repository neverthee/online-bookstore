package com.shixun.pojo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 发货记录表实体类
 */
@Data
public class Delivery {
    private String deliveryId;        // 发货记录号
    private String orderId;           // 所属订单号
    private LocalDateTime deliveryDate; // 发货日期
    private Integer deliveryQty;      // 本次发货总数量
    private String logisticsInfo;     // 物流信息

    // 关联对象
    private Order order;              // 订单信息

    // 辅助方法：解析物流信息
    public String getLogisticsCompany() {
        if (logisticsInfo != null && logisticsInfo.contains(":")) {
            return logisticsInfo.split(":")[0].trim();
        }
        return logisticsInfo;
    }

    public String getTrackingNumber() {
        if (logisticsInfo != null && logisticsInfo.contains(":")) {
            String[] parts = logisticsInfo.split(":");
            if (parts.length > 1) {
                return parts[1].trim();
            }
        }
        return null;
    }

    // 辅助方法：获取发货状态描述
    public String getDeliveryStatus() {
        if (deliveryDate == null) {
            return "待发货";
        }
        long daysSinceDelivery = java.time.temporal.ChronoUnit.DAYS.between(deliveryDate, LocalDateTime.now());
        if (daysSinceDelivery < 1) {
            return "今日已发货";
        } else if (daysSinceDelivery < 3) {
            return "运输中";
        } else if (daysSinceDelivery < 7) {
            return "即将到达";
        } else {
            return "运输完成";
        }
    }
}