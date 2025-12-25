package com.shixun.mapper;

import com.shixun.pojo.Supplier;
import org.apache.ibatis.annotations.*;

import java.util.List;

/**
 * 供应商 Mapper
 */
@Mapper
public interface SupplierMapper {

    /**
     * 分页查询供应商列表
     */
    @Select("SELECT SupplierID AS supplierId, SupplierName AS supplierName, " +
            "SupplierAddress AS supplierAddress, ContactPerson AS contactPerson, " +
            "ContactPhone AS contactPhone " +
            "FROM SUPPLIER " +
            "ORDER BY SupplierID " +
            "LIMIT #{offset}, #{size}")
    List<Supplier> findSuppliers(@Param("offset") Integer offset, @Param("size") Integer size);

    /**
     * 统计供应商总数
     */
    @Select("SELECT COUNT(*) FROM SUPPLIER")
    Long countSuppliers();

    /**
     * 根据供应商ID查询
     */
    @Select("SELECT SupplierID AS supplierId, SupplierName AS supplierName, " +
            "SupplierAddress AS supplierAddress, ContactPerson AS contactPerson, " +
            "ContactPhone AS contactPhone " +
            "FROM SUPPLIER WHERE SupplierID = #{supplierId}")
    Supplier findBySupplierId(@Param("supplierId") String supplierId);

    /**
     * 插入供应商
     */
    @Insert("INSERT INTO SUPPLIER (SupplierID, SupplierName, SupplierAddress, ContactPerson, ContactPhone) " +
            "VALUES (#{supplierId}, #{supplierName}, #{supplierAddress}, #{contactPerson}, #{contactPhone})")
    int insertSupplier(Supplier supplier);

    /**
     * 更新供应商
     */
    @Update("UPDATE SUPPLIER SET SupplierName = #{supplierName}, SupplierAddress = #{supplierAddress}, " +
            "ContactPerson = #{contactPerson}, ContactPhone = #{contactPhone} " +
            "WHERE SupplierID = #{supplierId}")
    int updateSupplier(Supplier supplier);

    /**
     * 删除供应商
     */
    @Delete("DELETE FROM SUPPLIER WHERE SupplierID = #{supplierId}")
    int deleteSupplier(@Param("supplierId") String supplierId);
}

