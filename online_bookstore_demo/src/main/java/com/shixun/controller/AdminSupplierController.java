package com.shixun.controller;

import com.shixun.pojo.PageResult;
import com.shixun.pojo.Result;
import com.shixun.pojo.Supplier;
import com.shixun.service.SupplierService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理端供应商管理接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminSupplierController {

    @Autowired
    private SupplierService supplierService;

    /**
     * 5.1 供应商列表
     * 路径：GET /api/admin/suppliers
     */
    @GetMapping("/suppliers")
    public Result getSuppliers(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            PageResult<Supplier> pageResult = supplierService.findSuppliers(page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询供应商列表失败：" + e.getMessage());
        }
    }

    /**
     * 5.2 新增供应商
     * 路径：POST /api/admin/suppliers
     */
    @PostMapping("/suppliers")
    public Result createSupplier(@RequestBody Supplier supplier) {
        try {
            Supplier created = supplierService.createSupplier(supplier);
            Map<String, Object> data = new HashMap<>();
            data.put("supplierId", created.getSupplierId());
            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("新增供应商失败：" + e.getMessage());
        }
    }

    /**
     * 5.3 更新供应商
     * 路径：PUT /api/admin/suppliers/{supplierId}
     */
    @PutMapping("/suppliers/{supplierId}")
    public Result updateSupplier(
            @PathVariable String supplierId,
            @RequestBody Supplier supplier) {
        try {
            int rows = supplierService.updateSupplier(supplierId, supplier);
            if (rows <= 0) {
                return Result.error("更新失败");
            }
            Map<String, Object> data = new HashMap<>();
            data.put("supplierId", supplierId);
            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新供应商失败：" + e.getMessage());
        }
    }

    /**
     * 5.4 删除供应商
     * 路径：DELETE /api/admin/suppliers/{supplierId}
     */
    @DeleteMapping("/suppliers/{supplierId}")
    public Result deleteSupplier(@PathVariable String supplierId) {
        try {
            int rows = supplierService.deleteSupplier(supplierId);
            if (rows <= 0) {
                return Result.error("删除失败");
            }
            return Result.success(null);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除供应商失败：" + e.getMessage());
        }
    }
}

