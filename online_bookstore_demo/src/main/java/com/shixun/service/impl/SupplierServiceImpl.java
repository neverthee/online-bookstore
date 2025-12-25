package com.shixun.service.impl;

import com.shixun.mapper.SupplierMapper;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.Supplier;
import com.shixun.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 供应商服务实现
 */
@Service
public class SupplierServiceImpl implements SupplierService {

    @Autowired
    private SupplierMapper supplierMapper;

    @Override
    public PageResult<Supplier> findSuppliers(Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100;
        }

        Integer offset = (page - 1) * size;
        List<Supplier> list = supplierMapper.findSuppliers(offset, size);
        Long total = supplierMapper.countSuppliers();

        return new PageResult<>(list, total);
    }

    @Override
    public Supplier createSupplier(Supplier supplier) {
        if (supplier.getSupplierId() == null || supplier.getSupplierId().trim().isEmpty()) {
            throw new IllegalArgumentException("供应商编号不能为空");
        }
        if (supplier.getSupplierName() == null || supplier.getSupplierName().trim().isEmpty()) {
            throw new IllegalArgumentException("供应商名称不能为空");
        }
        if (supplier.getSupplierAddress() == null || supplier.getSupplierAddress().trim().isEmpty()) {
            throw new IllegalArgumentException("供应商地址不能为空");
        }
        if (supplier.getContactPerson() == null || supplier.getContactPerson().trim().isEmpty()) {
            throw new IllegalArgumentException("联系人不能为空");
        }
        if (supplier.getContactPhone() == null || supplier.getContactPhone().trim().isEmpty()) {
            throw new IllegalArgumentException("联系电话不能为空");
        }

        // 检查供应商ID是否已存在
        Supplier exist = supplierMapper.findBySupplierId(supplier.getSupplierId());
        if (exist != null) {
            throw new IllegalArgumentException("供应商编号已存在");
        }

        int rows = supplierMapper.insertSupplier(supplier);
        if (rows <= 0) {
            throw new RuntimeException("新增供应商失败");
        }

        return supplierMapper.findBySupplierId(supplier.getSupplierId());
    }

    @Override
    public int updateSupplier(String supplierId, Supplier supplier) {
        if (supplierId == null || supplierId.trim().isEmpty()) {
            throw new IllegalArgumentException("供应商编号不能为空");
        }

        // 检查供应商是否存在
        Supplier exist = supplierMapper.findBySupplierId(supplierId);
        if (exist == null) {
            throw new IllegalArgumentException("供应商不存在");
        }

        supplier.setSupplierId(supplierId);
        return supplierMapper.updateSupplier(supplier);
    }

    @Override
    public int deleteSupplier(String supplierId) {
        if (supplierId == null || supplierId.trim().isEmpty()) {
            throw new IllegalArgumentException("供应商编号不能为空");
        }

        // 检查供应商是否存在
        Supplier exist = supplierMapper.findBySupplierId(supplierId);
        if (exist == null) {
            throw new IllegalArgumentException("供应商不存在");
        }

        return supplierMapper.deleteSupplier(supplierId);
    }
}

