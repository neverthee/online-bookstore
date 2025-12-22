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

    @Override
    public Book createBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("图书信息不能为空");
        }
        if (book.getBookId() == null || book.getBookId().trim().isEmpty()) {
            throw new IllegalArgumentException("书号不能为空");
        }
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        if (book.getAuthor1() == null || book.getAuthor1().trim().isEmpty()) {
            throw new IllegalArgumentException("主作者不能为空");
        }
        if (book.getPublisher() == null || book.getPublisher().trim().isEmpty()) {
            throw new IllegalArgumentException("出版社不能为空");
        }
        if (book.getPrice() == null) {
            throw new IllegalArgumentException("价格不能为空");
        }

        int rows = bookmapper.insertBook(book);
        if (rows <= 0) {
            throw new RuntimeException("新增图书失败，请稍后重试");
        }
        return bookmapper.findByBookId(book.getBookId());
    }

    @Override
    public int updateBook(String bookId, Book book) {
        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException("书号不能为空");
        }
        if (book == null) {
            throw new IllegalArgumentException("更新内容不能为空");
        }
        book.setBookId(bookId);
        return bookmapper.updateBook(book);
    }

    @Override
    public int deleteBook(String bookId) {
        if (bookId == null || bookId.trim().isEmpty()) {
            throw new IllegalArgumentException("书号不能为空");
        }
        return bookmapper.deleteBook(bookId);
    }
}
