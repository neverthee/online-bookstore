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
}


