package com.shixun.controller;

import com.shixun.mapper.bookmapper;
import com.shixun.pojo.Book;
import com.shixun.pojo.BookQueryDTO;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.Result;
import com.shixun.service.bookservice;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理端图书管理相关接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminBookController {

    @Autowired
    private bookservice bookservice;

    @Autowired
    private bookmapper bookmapper;

    /**
     * 3.1 图书列表（后台）
     * 路径：GET /api/admin/books
     * 描述：分页查询书目，支持关键词/出版社过滤
     *
     * 说明：
     * - 底层复用与顾客端 2.1 相同的查询逻辑（bookservice.findBooksByCondition）
     * - 仅在 URL 与权限上区分为后台接口
     */
    @GetMapping("/books")
    public Result getAdminBooks(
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
        // 与 3.1 文档约定一致：data 结构为 { list: [...], total: number }
        return Result.success(pageResult);
    }

    /**
     * 3.2 新增图书
     * 路径：POST /api/admin/books
     */
    @PostMapping("/books")
    public Result createBook(@RequestBody Book book) {
        try {
            Book created = bookservice.createBook(book);
            // 仅返回书号即可满足文档要求
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("bookId", created.getBookId());
            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("新增图书失败：" + e.getMessage());
        }
    }

    /**
     * 3.3 更新图书
     * 路径：PUT /api/admin/books/{bookId}
     */
    @PutMapping("/books/{bookId}")
    public Result updateBook(
            @PathVariable String bookId,
            @RequestBody Book book) {
        try {
            int rows = bookservice.updateBook(bookId, book);
            if (rows <= 0) {
                return Result.error("书号不存在或未发生修改");
            }
            java.util.Map<String, Object> data = new java.util.HashMap<>();
            data.put("bookId", bookId);
            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("更新图书失败：" + e.getMessage());
        }
    }

    /**
     * 3.4 删除图书
     * 路径：DELETE /api/admin/books/{bookId}
     */
    @DeleteMapping("/books/{bookId}")
    public Result deleteBook(@PathVariable String bookId) {
        try {
            int rows = bookservice.deleteBook(bookId);
            if (rows <= 0) {
                return Result.error("书号不存在");
            }
            return Result.success(null);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除图书失败：" + e.getMessage());
        }
    }

    /**
     * 3.5 库存调整
     * 路径：POST /api/admin/books/{bookId}/stock
     * 描述：管理员调整图书库存数量（入库/出库）
     */
    @PostMapping("/books/{bookId}/stock")
    public Result adjustStock(
            @PathVariable String bookId,
            @RequestBody Map<String, Object> body) {
        
        try {
            // 获取库存变化量
            Object deltaObj = body.get("delta");
            if (deltaObj == null) {
                return Result.error("库存变化量不能为空");
            }
            Integer delta;
            try {
                delta = Integer.parseInt(deltaObj.toString());
            } catch (NumberFormatException e) {
                return Result.error("库存变化量必须为整数");
            }
            if (delta == 0) {
                return Result.error("库存变化量不能为0");
            }

            // 获取调整原因（可选）
            String reason = body.get("reason") != null ? body.get("reason").toString() : null;

            // 查询调整前的库存
            Book oldBook = bookmapper.findByBookId(bookId);
            if (oldBook == null) {
                return Result.error("书号不存在");
            }
            Integer oldStockQty = oldBook.getStockQty() != null ? oldBook.getStockQty() : 0;
            
            // 调用service调整库存
            Book updatedBook = bookservice.adjustStock(bookId, delta);
            
            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("bookId", bookId);
            data.put("oldStockQty", oldStockQty);
            data.put("newStockQty", updatedBook.getStockQty());
            data.put("delta", delta);
            if (reason != null) {
                data.put("reason", reason);
            }

            return Result.success(data);

        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("库存调整失败：" + e.getMessage());
        }
    }
}
