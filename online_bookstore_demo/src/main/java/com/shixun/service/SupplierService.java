package com.shixun.service;

import com.shixun.pojo.PageResult;
import com.shixun.pojo.Supplier;

/**
 * 供应商服务接口
 */
public interface SupplierService {
    /**
     * 分页查询供应商列表
     */
    PageResult<Supplier> findSuppliers(Integer page, Integer size);

    /**
     * 新增供应商
     */
    Supplier createSupplier(Supplier supplier);

    /**
     * 更新供应商
     */
    int updateSupplier(String supplierId, Supplier supplier);

    /**
     * 删除供应商
     */
    int deleteSupplier(String supplierId);
}

