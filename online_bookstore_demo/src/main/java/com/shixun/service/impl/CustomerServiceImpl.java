package com.shixun.service.impl;

import com.shixun.mapper.CustomerMapper;
import com.shixun.pojo.Customer;
import com.shixun.pojo.PageResult;
import com.shixun.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 客户服务实现
 */
@Service
public class CustomerServiceImpl implements CustomerService {

    @Autowired
    private CustomerMapper customerMapper;

    @Override
    public PageResult<Customer> findCustomers(Integer page, Integer size) {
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
        List<Customer> list = customerMapper.findCustomers(offset, size);
        Long total = customerMapper.countCustomers();

        return new PageResult<>(list, total);
    }
}

