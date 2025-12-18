package com.shixun.mapper;

import com.shixun.pojo.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface bookmapper {

    @Select("select * from book")
    List<Book> findall();

    /**
     * 分页条件查询图书列表
     */
    @Select("<script>" +
            "SELECT BookID, Title, SeriesName, VolumeNo, Author1, Author2, Author3, Author4, " +
            "Publisher, Price, Keywords, CoverImage, StockQty, Suppliers, LocationCode " +
            "FROM BOOK " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (Title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Author1 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Author2 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Author3 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Author4 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Publisher LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='publisher != null and publisher != \"\"'>" +
            "AND Publisher = #{publisher} " +
            "</if>" +
            "LIMIT #{offset}, #{size}" +
            "</script>")
    List<Book> findBooksByCondition(@Param("keyword") String keyword,
                                     @Param("publisher") String publisher,
                                     @Param("offset") Integer offset,
                                     @Param("size") Integer size);

    /**
     * 统计符合条件的图书总数
     */
    @Select("<script>" +
            "SELECT COUNT(*) FROM BOOK " +
            "WHERE 1=1 " +
            "<if test='keyword != null and keyword != \"\"'>" +
            "AND (Title LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Author1 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Author2 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Author3 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Author4 LIKE CONCAT('%', #{keyword}, '%') " +
            "OR Publisher LIKE CONCAT('%', #{keyword}, '%')) " +
            "</if>" +
            "<if test='publisher != null and publisher != \"\"'>" +
            "AND Publisher = #{publisher} " +
            "</if>" +
            "</script>")
    Long countBooksByCondition(@Param("keyword") String keyword,
                                @Param("publisher") String publisher);
}
