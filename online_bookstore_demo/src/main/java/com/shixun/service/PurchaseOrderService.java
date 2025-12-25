package com.shixun.service;

import com.shixun.pojo.CreatePurchaseOrderDTO;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.PurchaseOrder;

/**
 * 采购单业务接口
 */
public interface PurchaseOrderService {

    /**
     * 创建采购单
     *
     * @param dto 创建采购单请求
     * @return 创建完成的采购单（含明细）
     */
    PurchaseOrder createPurchaseOrder(CreatePurchaseOrderDTO dto);

    /**
     * 分页查询采购单列表（含明细）
     *
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 分页结果
     */
    PageResult<PurchaseOrder> findPurchaseOrders(Integer page, Integer size);

    /**
     * 采购到货登记（单条明细）
     *
     * @param poid       采购单号
     * @param itemId     明细行号
     * @param arrivedQty 本次到货数量
     * @return 更新后的采购单（仅包含主表状态）
     */
    PurchaseOrder receivePurchase(String poid, Integer itemId, Integer arrivedQty);
}


