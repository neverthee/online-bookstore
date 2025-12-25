package com.shixun.mapper;

import com.shixun.pojo.PurchaseItem;
import com.shixun.pojo.PurchaseOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 采购单 Mapper
 */
@Mapper
public interface PurchaseOrderMapper {

    /**
     * 插入采购单主表
     */
    @Insert("INSERT INTO PURCHASE_ORDER (POID, SupplierID, PODate, POStatus) " +
            "VALUES (#{poid}, #{supplierId}, #{poDate}, #{poStatus})")
    int insertPurchaseOrder(PurchaseOrder purchaseOrder);

    /**
     * 插入采购明细
     */
    @Insert("INSERT INTO PURCHASE_ITEM (POID, ItemID, BookID, POQty, POPrice, ShortageID) " +
            "VALUES (#{poid}, #{itemId}, #{bookId}, #{poQty}, #{poPrice}, #{shortageId})")
    int insertPurchaseItem(PurchaseItem purchaseItem);

    /**
     * 根据前缀查询当前最大采购单号（用于生成 POID）
     */
    @Select("SELECT POID FROM PURCHASE_ORDER " +
            "WHERE POID LIKE CONCAT(#{prefix}, '%') " +
            "ORDER BY POID DESC LIMIT 1")
    String findMaxPoIdByPrefix(@Param("prefix") String prefix);

    /**
     * 分页查询采购单主表（按 PODate 倒序）
     */
    @Select("<script>" +
            "SELECT POID AS poid, SupplierID AS supplierId, PODate AS poDate, POStatus AS poStatus " +
            "FROM PURCHASE_ORDER " +
            "ORDER BY PODate DESC " +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<PurchaseOrder> findPurchaseOrders(@Param("offset") Integer offset,
                                           @Param("size") Integer size);

    /**
     * 统计采购单总数
     */
    @Select("SELECT COUNT(*) FROM PURCHASE_ORDER")
    Long countPurchaseOrders();

    /**
     * 根据 POID 查询采购明细列表
     */
    @Select("SELECT POID AS poid, ItemID AS itemId, BookID AS bookId, " +
            "POQty AS poQty, POPrice AS poPrice, ShortageID AS shortageId " +
            "FROM PURCHASE_ITEM WHERE POID = #{poid} ORDER BY ItemID")
    List<PurchaseItem> findPurchaseItemsByPoId(@Param("poid") String poid);

    /**
     * 根据采购单号查询主表
     */
    @Select("SELECT POID AS poid, SupplierID AS supplierId, PODate AS poDate, POStatus AS poStatus " +
            "FROM PURCHASE_ORDER WHERE POID = #{poid}")
    PurchaseOrder findPurchaseOrderById(@Param("poid") String poid);

    /**
     * 根据采购单号和明细行号查询单条明细
     */
    @Select("SELECT POID AS poid, ItemID AS itemId, BookID AS bookId, " +
            "POQty AS poQty, POPrice AS poPrice, ShortageID AS shortageId " +
            "FROM PURCHASE_ITEM WHERE POID = #{poid} AND ItemID = #{itemId}")
    PurchaseItem findPurchaseItemById(@Param("poid") String poid, @Param("itemId") Integer itemId);

    /**
     * 更新采购单状态
     */
    @Update("UPDATE PURCHASE_ORDER SET POStatus = #{poStatus} WHERE POID = #{poid}")
    int updatePurchaseOrderStatus(@Param("poid") String poid, @Param("poStatus") String poStatus);
}


