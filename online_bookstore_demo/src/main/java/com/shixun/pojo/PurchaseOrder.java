package com.shixun.pojo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;
import java.math.BigDecimal;

/**
 * 采购单主表实体类
 */
@Data
public class PurchaseOrder {
    private String poid;              // 采购单号
    private String supplierId;        // 供应商编号
    private LocalDateTime poDate;     // 采购单生成日期
    private String poStatus;          // 采购状态

    // 常量定义
    public static final String STATUS_PENDING = "未到货";
    public static final String STATUS_PARTIAL = "部分到货";
    public static final String STATUS_ARRIVED = "已到货";
    public static final String STATUS_CANCELLED = "已取消";

    // 关联对象
    private Supplier supplier;        // 供应商信息
    private List<PurchaseItem> items; // 采购明细列表

    // 辅助方法：状态检查
    public boolean isPending() {
        return STATUS_PENDING.equals(poStatus);
    }

    public boolean isCompleted() {
        return STATUS_ARRIVED.equals(poStatus);
    }

    public boolean isCancelled() {
        return STATUS_CANCELLED.equals(poStatus);
    }

    // 获取状态描述
    public String getStatusDescription() {
        switch(poStatus) {
            case STATUS_PENDING: return "等待到货";
            case STATUS_PARTIAL: return "部分到货";
            case STATUS_ARRIVED: return "全部到货";
            case STATUS_CANCELLED: return "已取消";
            default: return "未知状态";
        }
    }

    // 计算采购总金额
    public BigDecimal getTotalAmount() {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return items.stream()
                .map(item -> item.getTotalAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // 计算采购总数量
    public Integer getTotalQuantity() {
        if (items == null || items.isEmpty()) {
            return 0;
        }
        return items.stream()
                .mapToInt(PurchaseItem::getPoQty)
                .sum();
    }
}