package com.shixun.mapper;

import com.shixun.pojo.Customer;
import com.shixun.pojo.CreditLevel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;
import java.util.List;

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

    /**
     * 分页查询客户列表（按登录名排序）
     */
    @Select("SELECT CustomerID AS customerId, LoginName AS loginName, CustomerName AS customerName, " +
            "Address AS address, Phone AS phone, RegisterDate AS registerDate, " +
            "Balance AS balance, TotalAmount AS totalAmount, CreditLevelID AS creditLevelId " +
            "FROM CUSTOMER " +
            "ORDER BY LoginName " +
            "LIMIT #{offset}, #{size}")
    List<Customer> findCustomers(@Param("offset") Integer offset, @Param("size") Integer size);

    /**
     * 统计客户总数
     */
    @Select("SELECT COUNT(*) FROM CUSTOMER")
    Long countCustomers();
}

