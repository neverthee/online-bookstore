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

    /**
     * 新增图书
     */
    Book createBook(Book book);

    /**
     * 更新图书（按 bookId），仅更新非 null 字段
     */
    int updateBook(String bookId, Book book);

    /**
     * 删除图书
     */
    int deleteBook(String bookId);
}
