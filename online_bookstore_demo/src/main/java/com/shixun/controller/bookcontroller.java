package com.shixun.controller;

import com.shixun.pojo.Book;
import com.shixun.pojo.BookQueryDTO;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.Result;
import com.shixun.service.bookservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * 2.2 图书详情
     * 路径：GET /api/customer/books/{title}
     * 描述：获取单本书的详细信息
     */
    @GetMapping("/api/customer/books/{title}")
    public Result getBookDetail(@PathVariable String title) {
        try {
            Book book = bookservice.findBookByTitle(title);
            
            // 构建返回数据（按需求文档格式）
            Map<String, Object> bookData = new HashMap<>();
            bookData.put("bookId", book.getBookId());
            bookData.put("title", book.getTitle());
            bookData.put("publisher", book.getPublisher());
            bookData.put("price", book.getPrice());
            bookData.put("stockQty", book.getStockQty());
            bookData.put("minStockQty", 5); // 固定值，数据库表中无此字段
            bookData.put("locationCode", book.getLocationCode());
            
            return Result.success(bookData);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询图书详情失败：" + e.getMessage());
        }
    }
}
