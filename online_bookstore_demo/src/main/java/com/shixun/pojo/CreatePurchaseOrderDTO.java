package com.shixun.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 创建采购单请求 DTO
 * 对应文档 4.1 请求体结构
 */
@Data
public class CreatePurchaseOrderDTO {

    private String supplierId;
    private List<ItemDTO> items;

    @Data
    public static class ItemDTO {
        private String bookId;
        private Integer qty;
        private BigDecimal price;
        private String shortageId;
    }
}


