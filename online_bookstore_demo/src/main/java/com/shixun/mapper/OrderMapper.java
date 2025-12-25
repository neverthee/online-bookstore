package com.shixun.mapper;

import com.shixun.pojo.Order;
import com.shixun.pojo.OrderItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 订单Mapper接口
 */
@Mapper
public interface OrderMapper {

    /**
     * 插入订单主表
     */
    @Insert("INSERT INTO `ORDER` (OrderID, CustomerID, OrderDate, ShipAddress, ReceiverName, " +
            "ReceiverPhone, OrderAmount, OrderDiscount, OrderNetAmount, OrderStatus, PayStatus, Remark) " +
            "VALUES (#{orderId}, #{customerId}, #{orderDate}, #{shipAddress}, #{receiverName}, " +
            "#{receiverPhone}, #{orderAmount}, #{orderDiscount}, #{orderNetAmount}, " +
            "#{orderStatus}, #{payStatus}, #{remark})")
    int insertOrder(Order order);

    /**
     * 插入订单明细
     */
    @Insert("INSERT INTO ORDER_ITEM (OrderID, ItemID, BookID, ItemQty, ItemPrice, ItemDiscount, ItemAmount) " +
            "VALUES (#{orderId}, #{itemId}, #{bookId}, #{itemQty}, #{itemPrice}, #{itemDiscount}, #{itemAmount})")
    int insertOrderItem(OrderItem orderItem);

    /**
     * 根据订单ID查询订单信息
     */
    @Select("SELECT OrderID, CustomerID, OrderDate, ShipAddress, ReceiverName, ReceiverPhone, " +
            "OrderAmount, OrderDiscount, OrderNetAmount, OrderStatus, PayStatus, Remark " +
            "FROM `ORDER` WHERE OrderID = #{orderId}")
    Order findByOrderId(@Param("orderId") String orderId);

    /**
     * 根据订单ID查询订单明细列表
     */
    @Select("SELECT OrderID, ItemID, BookID, ItemQty, ItemPrice, ItemDiscount, ItemAmount " +
            "FROM ORDER_ITEM WHERE OrderID = #{orderId} ORDER BY ItemID")
    List<OrderItem> findOrderItemsByOrderId(@Param("orderId") String orderId);

    /**
     * 根据前缀查询最大订单号（用于生成订单号序号）
     */
    @Select("SELECT OrderID FROM `ORDER` WHERE OrderID LIKE CONCAT(#{prefix}, '%') " +
            "ORDER BY OrderID DESC LIMIT 1")
    String findMaxOrderIdByPrefix(@Param("prefix") String prefix);

    /**
     * 根据顾客ID分页查询订单列表（支持按状态筛选）
     */
    @Select("<script>" +
            "SELECT OrderID, CustomerID, OrderDate, ShipAddress, ReceiverName, ReceiverPhone, " +
            "OrderAmount, OrderDiscount, OrderNetAmount, OrderStatus, PayStatus, Remark " +
            "FROM `ORDER` " +
            "WHERE CustomerID = #{customerId} " +
            "<if test='status != null and status != \"\"'>" +
            "AND OrderStatus = #{status} " +
            "</if>" +
            "ORDER BY OrderDate DESC " +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<Order> findOrdersByCustomerId(@Param("customerId") String customerId,
                                       @Param("status") String status,
                                       @Param("offset") Integer offset,
                                       @Param("size") Integer size);

    /**
     * 统计顾客订单总数（支持按状态筛选）
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM `ORDER` " +
            "WHERE CustomerID = #{customerId} " +
            "<if test='status != null and status != \"\"'>" +
            "AND OrderStatus = #{status} " +
            "</if>" +
            "</script>")
    Long countOrdersByCustomerId(@Param("customerId") String customerId,
                                  @Param("status") String status);

    /**
     * 更新订单支付状态
     */
    @Update("UPDATE `ORDER` SET PayStatus = #{payStatus} WHERE OrderID = #{orderId}")
    int updatePayStatus(@Param("orderId") String orderId, @Param("payStatus") String payStatus);

    /**
     * 更新订单状态
     */
    @Update("UPDATE `ORDER` SET OrderStatus = #{orderStatus} WHERE OrderID = #{orderId}")
    int updateOrderStatus(@Param("orderId") String orderId, @Param("orderStatus") String orderStatus);

    /**
     * 管理员查询所有订单列表（按时间倒序，分页）
     */
    @Select("SELECT OrderID, CustomerID, OrderDate, ShipAddress, ReceiverName, ReceiverPhone, " +
            "OrderAmount, OrderDiscount, OrderNetAmount, OrderStatus, PayStatus, Remark " +
            "FROM `ORDER` " +
            "ORDER BY OrderDate DESC " +
            "LIMIT #{offset}, #{size}")
    List<Order> findAllOrders(@Param("offset") Integer offset, @Param("size") Integer size);

    /**
     * 统计所有订单总数
     */
    @Select("SELECT COUNT(*) FROM `ORDER`")
    Long countAllOrders();
}

