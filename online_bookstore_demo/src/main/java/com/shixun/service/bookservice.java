package com.shixun.service;


import com.shixun.pojo.Book;
import com.shixun.pojo.BookQueryDTO;
import com.shixun.pojo.PageResult;

import java.util.List;

public interface bookservice {
    List<Book> findall();

    /**
     * 分页条件查询图书列表
     */
    PageResult<Book> findBooksByCondition(BookQueryDTO queryDTO);
}
