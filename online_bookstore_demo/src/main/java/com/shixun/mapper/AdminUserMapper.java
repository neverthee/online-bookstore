package com.shixun.mapper;

import com.shixun.pojo.AdminUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface AdminUserMapper {

    @Select("SELECT AdminID, LoginName, LoginPassword, RealName, Role " +
            "FROM ADMIN_USER WHERE LoginName = #{loginName}")
    AdminUser findByLoginName(@Param("loginName") String loginName);
}

