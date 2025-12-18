package com.shixun.pojo;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 图书信息实体类
 */
@Data
public class Book {
    // 基础信息
    private String bookId;          // 书号
    private String title;           // 书名
    private String seriesName;      // 丛书名称
    private Integer volumeNo;       // 分册号

    // 作者信息（有序）
    private String author1;         // 作者1（必填）
    private String author2;         // 作者2（可选）
    private String author3;         // 作者3（可选）
    private String author4;         // 作者4（可选）

    // 出版信息
    private String publisher;       // 出版社
    private BigDecimal price;       // 定价

    // 描述信息
    private String keywords;        // 关键词列表（逗号分隔）
    private String coverImage;      // 封皮图片路径
    private String contentSummary;  // 内容简介（可选，可扩展）

    // 库存信息
    private Integer stockQty;       // 当前库存量
    private String suppliers;       // 供书商信息（逗号分隔）
    private String locationCode;    // 库存存放位置编码

    // 系统字段
    private LocalDateTime createTime; // 创建时间
    private LocalDateTime updateTime; // 更新时间

    // 辅助方法：获取作者列表（有序）
    public List<String> getAuthorList() {
        List<String> authors = new java.util.ArrayList<>();
        if (author1 != null && !author1.trim().isEmpty()) authors.add(author1);
        if (author2 != null && !author2.trim().isEmpty()) authors.add(author2);
        if (author3 != null && !author3.trim().isEmpty()) authors.add(author3);
        if (author4 != null && !author4.trim().isEmpty()) authors.add(author4);
        return authors;
    }

    // 辅助方法：获取关键词列表
    public List<String> getKeywordList() {
        if (keywords == null || keywords.trim().isEmpty()) {
            return new java.util.ArrayList<>();
        }
        return java.util.Arrays.asList(keywords.split(","));
    }
}