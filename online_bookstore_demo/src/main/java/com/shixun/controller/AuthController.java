package com.shixun.controller;

import com.shixun.mapper.AdminUserMapper;
import com.shixun.mapper.CustomerMapper;
import com.shixun.pojo.AdminUser;
import com.shixun.pojo.Customer;
import com.shixun.pojo.CustomerRegisterDTO;
import com.shixun.pojo.Result;
import com.shixun.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private CustomerMapper customerMapper;

    @Autowired
    private AdminUserMapper adminUserMapper;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 顾客登录
     */
    @PostMapping("/customer/login")
    public Result customerLogin(@RequestBody CustomerRegisterDTO dto) {
        String loginName = dto.getLoginName();
        String password = dto.getPassword();
        // 是否在登录失败时自动注册（前端确认后再传 true）
        boolean registerIfNotExists = Boolean.TRUE.equals(dto.getRegister());

        if (isBlank(loginName) || isBlank(password)) {
            return Result.error("登录名和密码不能为空");
        }

        Customer customer = customerMapper.findByLoginName(loginName);
        if (customer == null) {
            // 用户不存在的情况
            if (!registerIfNotExists) {
                // 第一次调用：提示前端“该用户未注册，是否立即注册”
                return Result.error("该用户未注册，是否立即注册");
            }
            // 用户选择注册，再次带 register=true 调用，执行插入
            customer = createNewCustomer(dto);
        } else if (!password.equals(customer.getLoginPassword())) {
            return Result.error("登录名或密码错误");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", customer.getCustomerId());
        claims.put("customerId", customer.getCustomerId());
        String token = jwtUtil.generateToken(customer.getCustomerId(), "customer", claims);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("customerId", customer.getCustomerId());
        data.put("customerName", customer.getCustomerName());
        data.put("creditLevelId", customer.getCreditLevelId());
        data.put("balance", customer.getBalance());

        return Result.success(data);
    }

    /**
     * 简化版注册逻辑：只使用 loginName 和 password，
     * 其他字段使用默认值或占位信息，便于后续在“客户管理”里再完善资料。
     */
    private Customer createNewCustomer(CustomerRegisterDTO dto) {
        Customer customer = new Customer();
        // 生成一个简单的 CustomerID：C + 时间戳
        customer.setCustomerId("C" + System.currentTimeMillis());
        customer.setLoginName(dto.getLoginName());
        customer.setLoginPassword(dto.getPassword());
        customer.setCustomerName(dto.getLoginName()); // 先用登录名作为客户名
        // 地址、手机号来自前端；如果没传则给默认值
        customer.setAddress(dto.getAddress() == null || dto.getAddress().trim().isEmpty()
                ? "未填写地址"
                : dto.getAddress().trim());
        customer.setPhone(dto.getPhone());
        customer.setBalance(java.math.BigDecimal.ZERO);
        customer.setTotalAmount(java.math.BigDecimal.ZERO);
        // 设为默认信用等级，例如 1 级；实际可以根据业务调整
        customer.setCreditLevelId(1);

        int rows = customerMapper.insertCustomer(customer);
        if (rows <= 0) {
            throw new RuntimeException("注册失败，请稍后重试");
        }
        return customerMapper.findByCustomerId(customer.getCustomerId());
    }

    /**
     * 管理员登录
     */
    @PostMapping("/admin/login")
    public Result adminLogin(@RequestBody Map<String, String> body) {
        String loginName = body.get("loginName");
        String password = body.get("password");

        if (isBlank(loginName) || isBlank(password)) {
            return Result.error("登录名和密码不能为空");
        }

        AdminUser adminUser = adminUserMapper.findByLoginName(loginName);
        if (adminUser == null || !password.equals(adminUser.getLoginPassword())) {
            return Result.error("登录名或密码错误");
        }

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", adminUser.getAdminId());
        claims.put("adminId", adminUser.getAdminId());
        claims.put("role", adminUser.getRole());
        String token = jwtUtil.generateToken(adminUser.getAdminId(), "admin", claims);

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("adminId", adminUser.getAdminId());
        data.put("realName", adminUser.getRealName());
        data.put("role", adminUser.getRole());

        return Result.success(data);
    }

    private boolean isBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}

