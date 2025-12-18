package com.shixun.service.impl;

import com.shixun.mapper.bookmapper;
import com.shixun.pojo.Book;
import com.shixun.pojo.BookQueryDTO;
import com.shixun.pojo.PageResult;
import com.shixun.service.bookservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class bookimpl implements bookservice {

    @Autowired
    private bookmapper bookmapper;
    
    @Override
    public List<Book> findall() {
        return bookmapper.findall();
    }

    @Override
    public PageResult<Book> findBooksByCondition(BookQueryDTO queryDTO) {
        // 设置默认值
        if (queryDTO.getPage() == null || queryDTO.getPage() < 1) {
            queryDTO.setPage(1);
        }
        if (queryDTO.getSize() == null || queryDTO.getSize() < 1) {
            queryDTO.setSize(10);
        }
        // 限制每页最大100条
        if (queryDTO.getSize() > 100) {
            queryDTO.setSize(100);
        }
        
        // 计算偏移量
        Integer offset = (queryDTO.getPage() - 1) * queryDTO.getSize();
        
        // 查询数据列表
        List<Book> bookList = bookmapper.findBooksByCondition(
                queryDTO.getKeyword(),
                queryDTO.getPublisher(),
                offset,
                queryDTO.getSize()
        );
        
        // 查询总数
        Long total = bookmapper.countBooksByCondition(
                queryDTO.getKeyword(),
                queryDTO.getPublisher()
        );
        
        return new PageResult<>(bookList, total);
    }
}
