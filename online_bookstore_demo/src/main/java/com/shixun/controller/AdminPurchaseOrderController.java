package com.shixun.controller;

import com.shixun.pojo.CreatePurchaseOrderDTO;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.PurchaseItem;
import com.shixun.pojo.PurchaseOrder;
import com.shixun.pojo.Result;
import com.shixun.service.PurchaseOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理端采购单相关接口
 */
@RestController
@RequestMapping("/api/admin")
public class AdminPurchaseOrderController {

    @Autowired
    private PurchaseOrderService purchaseOrderService;

    /**
     * 4.1 创建采购单
     * 路径：POST /api/admin/purchase-orders
     */
    @PostMapping("/purchase-orders")
    public Result createPurchaseOrder(@RequestBody CreatePurchaseOrderDTO dto) {
        try {
            PurchaseOrder po = purchaseOrderService.createPurchaseOrder(dto);

            Map<String, Object> data = new HashMap<>();
            data.put("poId", po.getPoid());
            data.put("poStatus", po.getPoStatus());

            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("创建采购单失败：" + e.getMessage());
        }
    }

    /**
     * 4.2 采购单列表（含明细）
     * 路径：GET /api/admin/purchase-orders
     */
    @GetMapping("/purchase-orders")
    public Result getPurchaseOrders(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        try {
            PageResult<PurchaseOrder> pageResult = purchaseOrderService.findPurchaseOrders(page, size);

            List<Map<String, Object>> list = new ArrayList<>();
            if (pageResult.getList() != null) {
                for (PurchaseOrder po : pageResult.getList()) {
                    Map<String, Object> item = new HashMap<>();
                    item.put("poId", po.getPoid());
                    item.put("supplierId", po.getSupplierId());
                    item.put("poStatus", po.getPoStatus());
                    item.put("poDate", po.getPoDate());

                    List<Map<String, Object>> detailList = new ArrayList<>();
                    if (po.getItems() != null) {
                        for (PurchaseItem detail : po.getItems()) {
                            Map<String, Object> d = new HashMap<>();
                            d.put("itemId", detail.getItemId());
                            d.put("bookId", detail.getBookId());
                            d.put("qty", detail.getPoQty());
                            d.put("price", detail.getPoPrice());
                            d.put("shortageId", detail.getShortageId());
                            detailList.add(d);
                        }
                    }
                    item.put("items", detailList);

                    list.add(item);
                }
            }

            Map<String, Object> data = new HashMap<>();
            data.put("list", list);
            data.put("total", pageResult.getTotal());

            return Result.success(data);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询采购单列表失败：" + e.getMessage());
        }
    }

    /**
     * 4.3 采购到货登记
     * 路径：POST /api/admin/purchase-orders/{poId}/receive
     */
    @PostMapping("/purchase-orders/{poId}/receive")
    public Result receivePurchase(
            @PathVariable String poId,
            @RequestBody Map<String, Object> body) {
        try {
            Object itemIdObj = body.get("itemId");
            Object arrivedQtyObj = body.get("arrivedQty");

            if (itemIdObj == null) {
                return Result.error("明细行号不能为空");
            }
            if (arrivedQtyObj == null) {
                return Result.error("到货数量不能为空");
            }

            Integer itemId;
            Integer arrivedQty;
            try {
                itemId = Integer.parseInt(itemIdObj.toString());
            } catch (NumberFormatException e) {
                return Result.error("明细行号必须为整数");
            }
            try {
                arrivedQty = Integer.parseInt(arrivedQtyObj.toString());
            } catch (NumberFormatException e) {
                return Result.error("到货数量必须为整数");
            }

            PurchaseOrder po = purchaseOrderService.receivePurchase(poId, itemId, arrivedQty);

            Map<String, Object> data = new HashMap<>();
            data.put("poStatus", po.getPoStatus());

            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("采购到货登记失败：" + e.getMessage());
        }
    }
}


