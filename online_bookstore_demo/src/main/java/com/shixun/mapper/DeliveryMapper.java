package com.shixun.mapper;

import com.shixun.pojo.Delivery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 发货记录Mapper接口
 */
@Mapper
public interface DeliveryMapper {

    /**
     * 插入发货记录
     */
    @Insert("INSERT INTO DELIVERY (DeliveryID, OrderID, DeliveryDate, DeliveryQty, LogisticsInfo) " +
            "VALUES (#{deliveryId}, #{orderId}, #{deliveryDate}, #{deliveryQty}, #{logisticsInfo})")
    int insertDelivery(Delivery delivery);

    /**
     * 根据订单ID查询发货记录列表
     */
    @Select("SELECT DeliveryID, OrderID, DeliveryDate, DeliveryQty, LogisticsInfo " +
            "FROM DELIVERY WHERE OrderID = #{orderId} ORDER BY DeliveryDate DESC")
    List<Delivery> findDeliveriesByOrderId(@Param("orderId") String orderId);
}

