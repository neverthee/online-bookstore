package com.shixun.service.impl;

import com.shixun.mapper.PurchaseOrderMapper;
import com.shixun.mapper.bookmapper;
import com.shixun.pojo.CreatePurchaseOrderDTO;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.PurchaseItem;
import com.shixun.pojo.PurchaseOrder;
import com.shixun.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 采购单业务实现
 */
@Service
public class PurchaseOrderServiceImpl implements PurchaseOrderService {

    @Autowired
    private PurchaseOrderMapper purchaseOrderMapper;

    @Autowired
    private bookmapper bookMapper;

    /**
     * 创建采购单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder createPurchaseOrder(CreatePurchaseOrderDTO dto) {
        if (dto == null) {
            throw new IllegalArgumentException("请求体不能为空");
        }
        if (dto.getSupplierId() == null || dto.getSupplierId().trim().isEmpty()) {
            throw new IllegalArgumentException("供应商编号不能为空");
        }
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new IllegalArgumentException("采购明细不能为空");
        }

        // 校验明细
        for (CreatePurchaseOrderDTO.ItemDTO item : dto.getItems()) {
            if (item.getBookId() == null || item.getBookId().trim().isEmpty()) {
                throw new IllegalArgumentException("书号不能为空");
            }
            if (item.getQty() == null || item.getQty() <= 0) {
                throw new IllegalArgumentException("采购数量必须大于0");
            }
            if (item.getPrice() == null || item.getPrice().signum() <= 0) {
                throw new IllegalArgumentException("采购单价必须大于0");
            }
        }

        // 生成采购单号：PO + 日期（YYYYMMDD）+ 4位序号
        String poid = generatePoId();

        // 构建主表
        PurchaseOrder po = new PurchaseOrder();
        po.setPoid(poid);
        po.setSupplierId(dto.getSupplierId());
        po.setPoDate(LocalDateTime.now());
        po.setPoStatus(PurchaseOrder.STATUS_PENDING);

        int headerRows = purchaseOrderMapper.insertPurchaseOrder(po);
        if (headerRows <= 0) {
            throw new RuntimeException("创建采购单失败");
        }

        // 插入明细
        List<PurchaseItem> items = new ArrayList<>();
        int itemId = 1;
        for (CreatePurchaseOrderDTO.ItemDTO itemDTO : dto.getItems()) {
            PurchaseItem item = new PurchaseItem();
            item.setPoid(poid);
            item.setItemId(itemId++);
            item.setBookId(itemDTO.getBookId());
            item.setPoQty(itemDTO.getQty());
            item.setPoPrice(itemDTO.getPrice());
            item.setShortageId(itemDTO.getShortageId());

            int detailRows = purchaseOrderMapper.insertPurchaseItem(item);
            if (detailRows <= 0) {
                throw new RuntimeException("创建采购明细失败");
            }
            items.add(item);
        }

        po.setItems(items);
        return po;
    }

    /**
     * 分页查询采购单列表（含明细）
     */
    @Override
    public PageResult<PurchaseOrder> findPurchaseOrders(Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1) {
            size = 10;
        }
        if (size > 100) {
            size = 100;
        }

        Integer offset = (page - 1) * size;

        List<PurchaseOrder> list = purchaseOrderMapper.findPurchaseOrders(offset, size);
        if (list != null && !list.isEmpty()) {
            for (PurchaseOrder po : list) {
                List<PurchaseItem> items = purchaseOrderMapper.findPurchaseItemsByPoId(po.getPoid());
                po.setItems(items);
            }
        }

        Long total = purchaseOrderMapper.countPurchaseOrders();
        return new PageResult<>(list, total);
    }

    /**
     * 采购到货登记（单条明细）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PurchaseOrder receivePurchase(String poid, Integer itemId, Integer arrivedQty) {
        if (poid == null || poid.trim().isEmpty()) {
            throw new IllegalArgumentException("采购单号不能为空");
        }
        if (itemId == null) {
            throw new IllegalArgumentException("明细行号不能为空");
        }
        if (arrivedQty == null || arrivedQty <= 0) {
            throw new IllegalArgumentException("到货数量必须大于0");
        }

        // 查询采购单
        PurchaseOrder po = purchaseOrderMapper.findPurchaseOrderById(poid);
        if (po == null) {
            throw new RuntimeException("采购单不存在");
        }
        if (PurchaseOrder.STATUS_CANCELLED.equals(po.getPoStatus())) {
            throw new RuntimeException("采购单已取消，不能登记到货");
        }

        // 查询采购明细
        PurchaseItem item = purchaseOrderMapper.findPurchaseItemById(poid, itemId);
        if (item == null) {
            throw new RuntimeException("采购明细不存在");
        }

        // 简单规则：到货数量不能大于采购数量（演示版，可根据需要放宽）
        if (arrivedQty > item.getPoQty()) {
            throw new RuntimeException("到货数量不能大于采购数量（采购数量：" + item.getPoQty()
                    + "，到货数量：" + arrivedQty + "）");
        }

        // 增加库存
        int rows = bookMapper.adjustStock(item.getBookId(), arrivedQty);
        if (rows <= 0) {
            throw new RuntimeException("更新库存失败");
        }

        // 更新采购单状态（仅按本次到货与该明细采购数量对比，未做整单统计）
        String newStatus = (arrivedQty < item.getPoQty())
                ? PurchaseOrder.STATUS_PARTIAL
                : PurchaseOrder.STATUS_ARRIVED;

        int statusRows = purchaseOrderMapper.updatePurchaseOrderStatus(poid, newStatus);
        if (statusRows <= 0) {
            throw new RuntimeException("更新采购单状态失败");
        }

        po.setPoStatus(newStatus);
        return po;
    }

    /**
     * 生成采购单号：PO + 日期（YYYYMMDD）+ 4位序号
     * 例如：PO202406180001
     */
    private String generatePoId() {
        String prefix = "PO" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String maxId = purchaseOrderMapper.findMaxPoIdByPrefix(prefix);
        if (maxId == null) {
            return prefix + "0001";
        }
        String seqStr = maxId.substring(prefix.length());
        int seq = 1;
        try {
            seq = Integer.parseInt(seqStr) + 1;
        } catch (NumberFormatException ignored) {
        }
        return prefix + String.format("%04d", seq);
    }
}


