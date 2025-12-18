package com.shixun.pojo;

import lombok.Data;
import java.util.List;

/**
 * 分页查询结果DTO
 */
@Data
public class PageResult<T> {
    private List<T> list;  // 数据列表
    private Long total;    // 总记录数

    public PageResult() {
    }

    public PageResult(List<T> list, Long total) {
        this.list = list;
        this.total = total;
    }
}

