package com.shixun.controller;

import com.shixun.pojo.Book;
import com.shixun.pojo.BookQueryDTO;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.Result;
import com.shixun.service.bookservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class bookcontroller {
    @Autowired
    private bookservice bookservice;


    @GetMapping("/showbooks")
    public Result showbooks() {
        List<Book> bookList = bookservice.findall();
        return Result.success(bookList);
    }

    /**
     * 2.1 图书列表查询（分页+条件查询）
     * 路径：GET /api/customer/books
     */
    @GetMapping("/api/customer/books")
    public Result getBooks(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String publisher,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        
        BookQueryDTO queryDTO = new BookQueryDTO();
        queryDTO.setKeyword(keyword);
        queryDTO.setPublisher(publisher);
        queryDTO.setPage(page);
        queryDTO.setSize(size);
        
        PageResult<Book> pageResult = bookservice.findBooksByCondition(queryDTO);
        return Result.success(pageResult);
    }
}
