package com.shixun.pojo;

import lombok.Data;

/**
 * 图书查询参数DTO
 */
@Data
public class BookQueryDTO {
    private String keyword;    // 关键词（书名/作者/出版社模糊查询）
    private String publisher;  // 出版社
    private Integer page = 1;  // 页码，默认1
    private Integer size = 10; // 每页大小，默认10
}

