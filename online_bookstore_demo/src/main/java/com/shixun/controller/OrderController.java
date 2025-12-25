package com.shixun.controller;

import com.shixun.mapper.CustomerMapper;
import com.shixun.pojo.CreateOrderDTO;
import com.shixun.pojo.Customer;
import com.shixun.pojo.Order;
import com.shixun.pojo.OrderItem;
import com.shixun.pojo.OrderItemVO;
import com.shixun.pojo.PageResult;
import com.shixun.pojo.Result;
import com.shixun.pojo.Shortage;
import com.shixun.service.OrderService;
import com.shixun.service.ShortageService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 订单控制器
 */
@RestController
@RequestMapping("/api/customer")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private ShortageService shortageService;

    @Autowired
    private CustomerMapper customerMapper;

    /**
     * 2.3 创建订单（直接下单）
     * 路径：POST /api/customer/orders
     * 描述：顾客在网上申请生成订单
     */
    @PostMapping("/orders")
    public Result createOrder(
            HttpServletRequest request,
            @RequestBody CreateOrderDTO createOrderDTO) {
        
        try {
            // 从 JWT 过滤器放入的属性中获取顾客ID
            String customerId = (String) request.getAttribute("userId");
            if (customerId == null || customerId.trim().isEmpty()) {
                return Result.error("顾客ID不能为空，请先登录");
            }

            // 参数校验
            if (createOrderDTO.getShipAddress() == null || createOrderDTO.getShipAddress().trim().isEmpty()) {
                return Result.error("收货地址不能为空");
            }
            if (createOrderDTO.getReceiverName() == null || createOrderDTO.getReceiverName().trim().isEmpty()) {
                return Result.error("收货人姓名不能为空");
            }
            if (createOrderDTO.getReceiverPhone() == null || createOrderDTO.getReceiverPhone().trim().isEmpty()) {
                return Result.error("收货人电话不能为空");
            }

            // 调用服务创建订单
            Order order = orderService.createOrder(customerId, createOrderDTO);

            // 构建返回的订单信息（包含明细）
            Map<String, Object> orderResponse = new HashMap<>();
            orderResponse.put("orderId", order.getOrderId());
            orderResponse.put("customerId", order.getCustomerId());
            orderResponse.put("orderDate", order.getOrderDate());
            orderResponse.put("shipAddress", order.getShipAddress());
            orderResponse.put("receiverName", order.getReceiverName());
            orderResponse.put("receiverPhone", order.getReceiverPhone());
            orderResponse.put("orderAmount", order.getOrderAmount());
            orderResponse.put("orderDiscount", order.getOrderDiscount());
            orderResponse.put("orderNetAmount", order.getOrderNetAmount());
            orderResponse.put("orderStatus", order.getOrderStatus());
            orderResponse.put("payStatus", order.getPayStatus());
            
            // 转换订单明细为VO（包含title字段）
            List<OrderItemVO> itemVOList = new ArrayList<>();
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    itemVOList.add(OrderItemVO.fromOrderItem(item));
                }
            }
            orderResponse.put("items", itemVOList);

            // 返回成功响应
            Result result = Result.success(orderResponse);
            result.setMsg("已成功生成");
            return result;

        } catch (RuntimeException e) {
            // 业务异常，返回错误信息
            return Result.error(e.getMessage());
        } catch (Exception e) {
            // 系统异常
            e.printStackTrace();
            return Result.error("创建订单失败：" + e.getMessage());
        }
    }

    /**
     * 2.4 订单列表
     * 路径：GET /api/customer/orders
     * 描述：顾客查看自己的订单
     */
    @GetMapping("/orders")
    public Result getOrderList(
            HttpServletRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        
        try {
            String customerId = (String) request.getAttribute("userId");
            if (customerId == null || customerId.trim().isEmpty()) {
                return Result.error("顾客ID不能为空，请先登录");
            }

            // 调用服务查询订单列表
            PageResult<Order> pageResult = orderService.findOrdersByCustomerId(customerId, status, page, size);

            // 返回成功响应
            return Result.success(pageResult);

        } catch (Exception e) {
            // 系统异常
            e.printStackTrace();
            return Result.error("查询订单列表失败：" + e.getMessage());
        }
    }

    /**
     * 2.5 订单详情
     * 路径：GET /api/customer/orders/{orderId}
     * 描述：查看订单头+明细
     */
    @GetMapping("/orders/{orderId}")
    public Result getOrderDetail(
            HttpServletRequest request,
            @PathVariable String orderId) {
        
        try {
            String customerId = (String) request.getAttribute("userId");
            if (customerId == null || customerId.trim().isEmpty()) {
                return Result.error("顾客ID不能为空，请先登录");
            }

            // 查询订单详情
            Order order = orderService.findOrderDetail(customerId, orderId);

            // 构建返回数据
            Map<String, Object> orderData = new HashMap<>();
            orderData.put("orderId", order.getOrderId());
            orderData.put("orderDate", order.getOrderDate());
            orderData.put("shipAddress", order.getShipAddress());
            orderData.put("orderAmount", order.getOrderAmount());
            orderData.put("orderDiscount", order.getOrderDiscount());
            orderData.put("orderNetAmount", order.getOrderNetAmount());
            orderData.put("orderStatus", order.getOrderStatus());
            orderData.put("payStatus", order.getPayStatus());
            
            // 转换订单明细
            List<Map<String, Object>> items = new ArrayList<>();
            if (order.getItems() != null) {
                for (OrderItem item : order.getItems()) {
                    Map<String, Object> itemMap = new HashMap<>();
                    itemMap.put("itemId", item.getItemId());
                    itemMap.put("bookId", item.getBookId());
                    itemMap.put("title", item.getBook() != null ? item.getBook().getTitle() : null);
                    itemMap.put("qty", item.getItemQty());
                    itemMap.put("price", item.getItemPrice());
                    itemMap.put("amount", item.getItemAmount());
                    items.add(itemMap);
                }
            }
            orderData.put("items", items);

            return Result.success(orderData);

        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("查询订单详情失败：" + e.getMessage());
        }
    }

    /**
     * 2.6 余额支付订单
     * 路径：POST /api/customer/orders/{orderId}/pay
     * 描述：余额/授信支付，成功后更新支付状态
     */
    @PostMapping("/orders/{orderId}/pay")
    public Result payOrder(
            HttpServletRequest request,
            @PathVariable String orderId) {
        
        try {
            String customerId = (String) request.getAttribute("userId");
            if (customerId == null || customerId.trim().isEmpty()) {
                return Result.error("顾客ID不能为空，请先登录");
            }

            // 调用服务支付订单
            boolean paid = orderService.payOrder(customerId, orderId);

            // 构建返回数据
            Map<String, Object> payResult = new HashMap<>();
            payResult.put("paid", paid);
            payResult.put("payStatus", "已支付");

            // 返回成功响应
            return Result.success(payResult);

        } catch (RuntimeException e) {
            // 业务异常，返回错误信息
            return Result.error(e.getMessage());
        } catch (Exception e) {
            // 系统异常
            e.printStackTrace();
            return Result.error("支付失败：" + e.getMessage());
        }
    }

    /**
     * 2.8 缺书登记
     * 路径：POST /api/customer/shortages
     * 描述：顾客可以登记任意书的缺书记录
     */
    @PostMapping("/shortages")
    public Result createShortage(
            HttpServletRequest request,
            @RequestBody Map<String, Object> body) {
        try {
            String customerId = (String) request.getAttribute("userId"); // 未登录场景可为 null

            Object titleObj = body.get("title");
            Object qtyObj = body.get("qty");

            if (titleObj == null || titleObj.toString().trim().isEmpty()) {
                return Result.error("书名不能为空");
            }

            Integer qty;
            try {
                qty = qtyObj == null ? null : Integer.parseInt(qtyObj.toString());
            } catch (NumberFormatException e) {
                return Result.error("缺书数量必须为整数");
            }

            if (qty == null || qty <= 0) {
                return Result.error("缺书数量必须大于0");
            }

            // 创建缺书记录
            Shortage shortage = shortageService.createCustomerShortageByTitle(customerId, titleObj.toString().trim(), qty);

            Map<String, Object> data = new HashMap<>();
            data.put("shortageId", shortage.getShortageId());
            data.put("status", shortage.getShortageStatus());
            data.put("bookId", shortage.getBookId());

            return Result.success(data);
        } catch (IllegalArgumentException e) {
            return Result.error(e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("缺书登记失败：" + e.getMessage());
        }
    }

    /**
     * 2.9 账户充值
     * 路径：POST /api/customer/recharge
     * 描述：顾客账户充值，增加账户余额（学习型项目，仅演示功能）
     */
    @PostMapping("/recharge")
    public Result recharge(
            HttpServletRequest request,
            @RequestBody Map<String, Object> body) {
        
        try {
            String customerId = (String) request.getAttribute("userId");
            if (customerId == null || customerId.trim().isEmpty()) {
                return Result.error("顾客ID不能为空，请先登录");
            }

            // 获取充值金额
            Object amountObj = body.get("amount");
            if (amountObj == null) {
                return Result.error("充值金额不能为空");
            }
            BigDecimal amount;
            try {
                amount = new BigDecimal(amountObj.toString());
            } catch (NumberFormatException e) {
                return Result.error("充值金额格式错误");
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return Result.error("充值金额必须大于0");
            }

            // 获取支付方式
            Object paymentMethodObj = body.get("paymentMethod");
            if (paymentMethodObj == null || paymentMethodObj.toString().trim().isEmpty()) {
                return Result.error("支付方式不能为空");
            }
            String paymentMethod = paymentMethodObj.toString().trim();
            
            // 验证支付方式
            if (!paymentMethod.equals("微信") && !paymentMethod.equals("支付宝") && !paymentMethod.equals("银行卡")) {
                return Result.error("支付方式必须是：微信、支付宝或银行卡");
            }

            // 更新余额
            int updateResult = customerMapper.updateBalance(customerId, amount);
            if (updateResult <= 0) {
                return Result.error("充值失败，请稍后重试");
            }

            // 查询更新后的余额
            Customer customer = customerMapper.findByCustomerId(customerId);
            if (customer == null) {
                return Result.error("顾客信息不存在");
            }

            // 构建返回数据
            Map<String, Object> data = new HashMap<>();
            data.put("balance", customer.getBalance());
            data.put("rechargeAmount", amount);
            data.put("paymentMethod", paymentMethod);

            return Result.success(data);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("充值失败：" + e.getMessage());
        }
    }
}

