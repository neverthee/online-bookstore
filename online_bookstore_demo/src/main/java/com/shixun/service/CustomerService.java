package com.shixun.service;

import com.shixun.pojo.Customer;
import com.shixun.pojo.PageResult;

/**
 * 客户服务接口
 */
public interface CustomerService {
    /**
     * 分页查询客户列表（按登录名排序）
     */
    PageResult<Customer> findCustomers(Integer page, Integer size);
}

