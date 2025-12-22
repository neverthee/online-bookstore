package com.shixun.pojo;

import lombok.Data;

/**
 * 创建发货记录请求DTO
 */
@Data
public class CreateDeliveryDTO {
    private String deliveryId;      // 发货记录号
    private Integer deliveryQty;    // 本次发货总数量
    private String logisticsInfo;    // 物流信息
}

