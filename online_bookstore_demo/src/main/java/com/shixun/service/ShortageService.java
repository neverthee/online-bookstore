package com.shixun.service;

import com.shixun.pojo.PageResult;
import com.shixun.pojo.Shortage;

/**
 * 缺书登记业务接口
 */
public interface ShortageService {

    /**
     * 顾客登记缺书
     *
     * @param customerId 登录顾客ID（未登录可为 null）
     * @param bookId     书号
     * @param qty        缺书数量
     * @return 创建后的缺书记录
     */
    Shortage createCustomerShortage(String customerId, String bookId, Integer qty);

    /**
     * 管理端分页查询缺书记录列表
     *
     * @param page 页码（从1开始）
     * @param size 每页大小
     * @return 分页结果
     */
    PageResult<Shortage> findShortages(Integer page, Integer size);
}


