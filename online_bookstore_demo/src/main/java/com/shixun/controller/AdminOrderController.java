package com.shixun.controller;

import com.shixun.pojo.CreateDeliveryDTO;
import com.shixun.pojo.Result;
import com.shixun.service.DeliveryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理端订单控制器
 */
@RestController
@RequestMapping("/api/admin")
public class AdminOrderController {

    @Autowired
    private DeliveryService deliveryService;

    /**
     * 7.3 发货
     * 路径：POST /api/admin/orders/{orderId}/deliveries
     * 描述：创建一次发货记录并更新库存
     */
    @PostMapping("/orders/{orderId}/deliveries")
    public Result createDelivery(
            @PathVariable String orderId,
            @RequestBody CreateDeliveryDTO createDeliveryDTO) {
        
        try {
            // 参数校验
            if (createDeliveryDTO.getDeliveryId() == null || createDeliveryDTO.getDeliveryId().trim().isEmpty()) {
                return Result.error("发货记录号不能为空");
            }
            if (createDeliveryDTO.getDeliveryQty() == null || createDeliveryDTO.getDeliveryQty() <= 0) {
                return Result.error("发货数量必须大于0");
            }
            if (createDeliveryDTO.getLogisticsInfo() == null || createDeliveryDTO.getLogisticsInfo().trim().isEmpty()) {
                return Result.error("物流信息不能为空");
            }

            // 调用服务创建发货记录
            String orderStatus = deliveryService.createDelivery(orderId, createDeliveryDTO);

            // 构建返回数据
            Map<String, Object> result = new HashMap<>();
            result.put("orderStatus", orderStatus);

            // 返回成功响应
            return Result.success(result);

        } catch (RuntimeException e) {
            // 业务异常，返回错误信息
            return Result.error(e.getMessage());
        } catch (Exception e) {
            // 系统异常
            e.printStackTrace();
            return Result.error("发货失败：" + e.getMessage());
        }
    }
}

