package com.shixun.controller;

import com.shixun.pojo.PageResult;
import com.shixun.pojo.Result;
import com.shixun.pojo.Shortage;
import com.shixun.service.ShortageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端缺书管理相关接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminShortageController {

    @Autowired
    private ShortageService shortageService;

    /**
     * 3.6 缺书列表
     * 路径：GET /api/admin/shortages
     * 描述：管理员在后台查看所有缺书记录
     */
    @GetMapping("/shortages")
    public Result getShortageList(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            // 查询分页数据
            PageResult<Shortage> pageResult = shortageService.findShortages(page, size);

            // 将实体转换为文档中约定的简洁结构
            List<Map<String, Object>> dtoList = new ArrayList<>();
            if (pageResult.getList() != null) {
                for (Shortage shortage : pageResult.getList()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("shortageId", shortage.getShortageId());
                    item.put("bookId", shortage.getBookId());
                    // 书名：优先从关联的 Book 中取 Title
                    String title = null;
                    if (shortage.getBook() != null) {
                        title = shortage.getBook().getTitle();
                    }
                    item.put("title", title);
                    item.put("shortageQty", shortage.getShortageQty());
                    item.put("shortageSource", shortage.getShortageSource());
                    item.put("shortageStatus", shortage.getShortageStatus());
                    item.put("shortageDate", shortage.getShortageDate());
                    item.put("customerId", shortage.getCustomerId());
                    dtoList.add(item);
                }
            }

            Map<String, Object> data = new HashMap<>();
            data.put("list", dtoList);
            data.put("total", pageResult.getTotal());

            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询缺书列表失败：" + e.getMessage());
        }
    }
}


