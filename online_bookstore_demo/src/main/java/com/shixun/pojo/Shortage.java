package com.shixun.pojo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 缺书登记表实体类
 */
@Data
public class Shortage {
    private String shortageId;        // 缺书记录号
    private String bookId;            // 书号
    private String customerId;        // 顾客编号
    private Integer shortageQty;      // 缺书数量
    private LocalDateTime shortageDate; // 登记日期
    private String shortageSource;    // 缺书来源
    private String shortageStatus;    // 处理状态

    // 常量定义
    public static final String SOURCE_STOCK = "库存不足";
    public static final String SOURCE_CUSTOMER = "顾客登记";
    public static final String SOURCE_OTHER = "其他";

    public static final String STATUS_PENDING = "未处理";
    public static final String STATUS_PO_GENERATED = "已生成采购单";
    public static final String STATUS_ARRIVED = "已到货";
    public static final String STATUS_CLOSED = "已关闭";

    // 关联对象
    private Book book;                // 图书信息
    private Customer customer;        // 顾客信息（如果是顾客登记）

    // 辅助方法：是否由顾客登记
    public boolean isCustomerRegistered() {
        return SOURCE_CUSTOMER.equals(shortageSource);
    }

    // 辅助方法：是否需要紧急处理
    public boolean needUrgentProcess() {
        return shortageQty != null && shortageQty >= 10;
    }

    // 获取缺书来源描述
    public String getSourceDescription() {
        switch(shortageSource) {
            case SOURCE_STOCK: return "库存不足自动登记";
            case SOURCE_CUSTOMER: return "顾客需求登记";
            case SOURCE_OTHER: return "其他原因";
            default: return "未知来源";
        }
    }

    // 获取状态描述
    public String getStatusDescription() {
        switch(shortageStatus) {
            case STATUS_PENDING: return "待处理";
            case STATUS_PO_GENERATED: return "采购中";
            case STATUS_ARRIVED: return "已到货";
            case STATUS_CLOSED: return "已处理";
            default: return "未知状态";
        }
    }
}