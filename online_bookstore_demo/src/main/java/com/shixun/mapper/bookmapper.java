package com.shixun.mapper;

import com.shixun.pojo.Book;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface bookmapper {

    @Select("select * from book")
    List<Book> findall();

    /**
     * 新增图书
     */
    @Insert("INSERT INTO BOOK " +
            "(BookID, Title, SeriesName, VolumeNo, Author1, Author2, Author3, Author4, " +
            "Publisher, Price, Keywords, CoverImage, StockQty, Suppliers, LocationCode) " +
            "VALUES (#{bookId}, #{title}, #{seriesName}, #{volumeNo}, #{author1}, #{author2}, #{author3}, #{author4}, " +
            "#{publisher}, #{price}, #{keywords}, #{coverImage}, " +
            "COALESCE(#{stockQty}, 0), #{suppliers}, #{locationCode})")
    int insertBook(Book book);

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

    /**
     * 根据书号查询图书信息
     */
    @Select("SELECT BookID, Title, SeriesName, VolumeNo, Author1, Author2, Author3, Author4, " +
            "Publisher, Price, Keywords, CoverImage, StockQty, Suppliers, LocationCode " +
            "FROM BOOK WHERE BookID = #{bookId}")
    Book findByBookId(@Param("bookId") String bookId);

    /**
     * 更新图书库存（减少库存，用于发货）
     */
    @Update("UPDATE BOOK SET StockQty = StockQty - #{qty} WHERE BookID = #{bookId} AND StockQty >= #{qty}")
    int decreaseStock(@Param("bookId") String bookId, @Param("qty") Integer qty);

    /**
     * 根据书号更新图书基础信息（动态更新，仅更新非 null 字段，不包含库存增减逻辑）
     */
    @Update("<script>" +
            "UPDATE BOOK " +
            "<set>" +
            "  <if test='title != null'>Title = #{title},</if>" +
            "  <if test='seriesName != null'>SeriesName = #{seriesName},</if>" +
            "  <if test='volumeNo != null'>VolumeNo = #{volumeNo},</if>" +
            "  <if test='author1 != null'>Author1 = #{author1},</if>" +
            "  <if test='author2 != null'>Author2 = #{author2},</if>" +
            "  <if test='author3 != null'>Author3 = #{author3},</if>" +
            "  <if test='author4 != null'>Author4 = #{author4},</if>" +
            "  <if test='publisher != null'>Publisher = #{publisher},</if>" +
            "  <if test='price != null'>Price = #{price},</if>" +
            "  <if test='keywords != null'>Keywords = #{keywords},</if>" +
            "  <if test='coverImage != null'>CoverImage = #{coverImage},</if>" +
            "  <if test='suppliers != null'>Suppliers = #{suppliers},</if>" +
            "  <if test='locationCode != null'>LocationCode = #{locationCode},</if>" +
            "</set>" +
            "WHERE BookID = #{bookId}" +
            "</script>")
    int updateBook(Book book);

    /**
     * 根据书号删除图书
     */
    @Delete("DELETE FROM BOOK WHERE BookID = #{bookId}")
    int deleteBook(@Param("bookId") String bookId);
}
