package com.shixun.pojo;

import lombok.Data;
import java.util.List;

/**
 * 供应商信息表实体类
 */
@Data
public class Supplier {
    private String supplierId;        // 供应商编号
    private String supplierName;      // 供应商名称
    private String supplierAddress;   // 供应商地址
    private String contactPerson;     // 联系人
    private String contactPhone;      // 联系电话

    // 关联对象
    private List<SupplierBook> supplyBooks; // 供书关系列表
    private List<PurchaseOrder> purchaseOrders; // 采购订单列表

    // 辅助方法：获取联系人信息
    public String getContactInfo() {
        return contactPerson + " (" + contactPhone + ")";
    }

    // 辅助方法：判断是否为本地供应商
    public boolean isLocalSupplier() {
        if (supplierAddress == null) return false;
        return supplierAddress.contains("北京") ||
                supplierAddress.contains("上海") ||
                supplierAddress.contains("广州");
    }

    // 获取地址简写
    public String getShortAddress() {
        if (supplierAddress == null || supplierAddress.length() <= 20) {
            return supplierAddress;
        }
        return supplierAddress.substring(0, 20) + "...";
    }
}