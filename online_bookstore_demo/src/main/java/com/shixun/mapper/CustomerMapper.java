package com.shixun.mapper;

import com.shixun.pojo.Customer;
import com.shixun.pojo.CreditLevel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

/**
 * 顾客Mapper接口
 */
@Mapper
public interface CustomerMapper {

    /**
     * 根据顾客ID查询顾客信息
     */
    @Select("SELECT CustomerID, LoginName, LoginPassword, CustomerName, Address, Phone, " +
            "RegisterDate, Balance, TotalAmount, CreditLevelID " +
            "FROM CUSTOMER WHERE CustomerID = #{customerId}")
    Customer findByCustomerId(@Param("customerId") String customerId);

    /**
     * 根据信用等级ID查询信用等级信息
     */
    @Select("SELECT CreditLevelID, LevelName, DiscountRate, AllowOverdraft, OverdraftLimit " +
            "FROM CREDIT_LEVEL WHERE CreditLevelID = #{creditLevelId}")
    CreditLevel findCreditLevelById(@Param("creditLevelId") Integer creditLevelId);

    /**
     * 更新顾客余额
     */
    @Update("UPDATE CUSTOMER SET Balance = Balance + #{delta} WHERE CustomerID = #{customerId}")
    int updateBalance(@Param("customerId") String customerId, @Param("delta") BigDecimal delta);

    /**
     * 根据登录名查询顾客
     */
    @Select("SELECT CustomerID, LoginName, LoginPassword, CustomerName, Address, Phone, " +
            "RegisterDate, Balance, TotalAmount, CreditLevelID " +
            "FROM CUSTOMER WHERE LoginName = #{loginName}")
    Customer findByLoginName(@Param("loginName") String loginName);

    /**
     * 新增顾客（简化注册用）
     */
    @Update("INSERT INTO CUSTOMER (CustomerID, LoginName, LoginPassword, CustomerName, Address, Phone, RegisterDate, Balance, TotalAmount, CreditLevelID) " +
            "VALUES (#{customerId}, #{loginName}, #{loginPassword}, #{customerName}, #{address}, #{phone}, NOW(), #{balance}, #{totalAmount}, #{creditLevelId})")
    int insertCustomer(Customer customer);
}

