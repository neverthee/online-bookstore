package com.shixun.service.impl;

import com.shixun.mapper.ShortageMapper;
import com.shixun.mapper.bookmapper;
import com.shixun.pojo.Book;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.Shortage;
import com.shixun.service.ShortageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 缺书登记业务实现
 */
@Service
public class ShortageServiceImpl implements ShortageService {

    @Autowired
    private ShortageMapper shortageMapper;

    @Autowired
    private bookmapper bookMapper;

    @Override
    public Shortage createCustomerShortageByTitle(String customerId, String title, Integer qty) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("书名不能为空");
        }
        if (qty == null || qty <= 0) {
            throw new IllegalArgumentException("缺书数量必须大于0");
        }

        // 1. 根据书名查找图书
        Book book = bookMapper.findByTitle(title.trim());
        String bookId;
        
        if (book != null) {
            // 如果找到，使用现有的BookID
            bookId = book.getBookId();
        } else {
            // 如果未找到，创建临时图书记录
            bookId = createTempBook(title.trim());
        }

        // 2. 生成 ShortageID：例如 S202412220001
        String prefix = "S" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String maxId = shortageMapper.findMaxShortageIdByPrefix(prefix);
        String newId;
        if (maxId == null) {
            newId = prefix + "0001";
        } else {
            String seqStr = maxId.substring(prefix.length());
            int seq = Integer.parseInt(seqStr) + 1;
            newId = prefix + String.format("%04d", seq);
        }

        // 3. 创建缺书记录
        Shortage shortage = new Shortage();
        shortage.setShortageId(newId);
        shortage.setBookId(bookId);
        shortage.setCustomerId(customerId);
        shortage.setShortageQty(qty);
        shortage.setShortageDate(LocalDateTime.now());
        shortage.setShortageSource(Shortage.SOURCE_CUSTOMER);
        shortage.setShortageStatus(Shortage.STATUS_PENDING);

        int rows = shortageMapper.insertShortage(shortage);
        if (rows <= 0) {
            throw new RuntimeException("缺书登记失败，请稍后重试");
        }

        return shortage;
    }

    /**
     * 创建临时图书记录（用于缺书登记时书名不存在的情况）
     * @param title 书名
     * @return 生成的BookID
     */
    private String createTempBook(String title) {
        // 生成 BookID：例如 B202412220001
        String prefix = "B" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String maxId = bookMapper.findMaxBookIdByPrefix(prefix);
        String newBookId;
        if (maxId == null) {
            newBookId = prefix + "0001";
        } else {
            String seqStr = maxId.substring(prefix.length());
            int seq = Integer.parseInt(seqStr) + 1;
            newBookId = prefix + String.format("%04d", seq);
        }

        // 创建临时图书记录，使用默认值填充必填字段
        Book tempBook = new Book();
        tempBook.setBookId(newBookId);
        tempBook.setTitle(title);
        tempBook.setAuthor1("待补充");  // 必填字段，使用默认值
        tempBook.setPublisher("待补充"); // 必填字段，使用默认值
        tempBook.setPrice(java.math.BigDecimal.ZERO); // 必填字段，使用默认值0
        tempBook.setStockQty(0); // 库存为0

        int rows = bookMapper.insertBook(tempBook);
        if (rows <= 0) {
            throw new RuntimeException("创建临时图书记录失败，请稍后重试");
        }

        return newBookId;
    }

    /**
     * 管理端分页查询缺书记录列表
     */
    @Override
    public PageResult<Shortage> findShortages(Integer page, Integer size) {
        // 设置默认值
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        // 限制每页最大100条
        if (size > 100) {
            size = 100;
        }

        // 计算偏移量
        Integer offset = (page - 1) * size;

        // 查询缺书记录列表
        java.util.List<Shortage> list = shortageMapper.findShortages(offset, size);
        if (list != null && !list.isEmpty()) {
            // 为每条记录补充图书基本信息，方便前端展示标题等
            for (Shortage shortage : list) {
                if (shortage.getBookId() != null) {
                    Book book = bookMapper.findByBookId(shortage.getBookId());
                    shortage.setBook(book);
                }
            }
        }

        // 查询总数
        Long total = shortageMapper.countShortages();

        return new PageResult<>(list, total);
    }
}


