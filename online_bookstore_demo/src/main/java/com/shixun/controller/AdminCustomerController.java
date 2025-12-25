package com.shixun.controller;

import com.shixun.pojo.PageResult;
import com.shixun.pojo.Result;
import com.shixun.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端客户管理接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminCustomerController {

    @Autowired
    private CustomerService customerService;

    /**
     * 6.1 客户列表
     * 路径：GET /api/admin/customers
     */
    @GetMapping("/customers")
    public Result getCustomers(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            PageResult pageResult = customerService.findCustomers(page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询客户列表失败：" + e.getMessage());
        }
    }
}

