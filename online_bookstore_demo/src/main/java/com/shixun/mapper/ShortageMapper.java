package com.shixun.mapper;

import com.shixun.pojo.Shortage;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 缺书登记 Mapper
 */
@Mapper
public interface ShortageMapper {

    /**
     * 插入一条缺书记录
     */
    @Insert("INSERT INTO SHORTAGE " +
            "(ShortageID, BookID, CustomerID, ShortageQty, ShortageDate, ShortageSource, ShortageStatus) " +
            "VALUES (#{shortageId}, #{bookId}, #{customerId}, #{shortageQty}, #{shortageDate}, " +
            "#{shortageSource}, #{shortageStatus})")
    int insertShortage(Shortage shortage);

    /**
     * 根据前缀查询当前最大缺书编号（用于生成 ShortageID）
     */
    @org.apache.ibatis.annotations.Select(
            "SELECT ShortageID FROM SHORTAGE " +
            "WHERE ShortageID LIKE CONCAT(#{prefix}, '%') " +
            "ORDER BY ShortageID DESC LIMIT 1")
    String findMaxShortageIdByPrefix(@Param("prefix") String prefix);

    /**
     * 分页查询所有缺书记录（按登记时间倒序）
     */
    @Select("SELECT ShortageID AS shortageId, BookID AS bookId, CustomerID AS customerId, " +
            "ShortageQty AS shortageQty, ShortageDate AS shortageDate, " +
            "ShortageSource AS shortageSource, ShortageStatus AS shortageStatus " +
            "FROM SHORTAGE " +
            "ORDER BY ShortageDate DESC " +
            "LIMIT #{offset}, #{size}")
    List<Shortage> findShortages(@Param("offset") Integer offset,
                                 @Param("size") Integer size);

    /**
     * 统计缺书记录总数
     */
    @Select("SELECT COUNT(*) FROM SHORTAGE")
    Long countShortages();
}


