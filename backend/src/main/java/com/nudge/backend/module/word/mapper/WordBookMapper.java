package com.nudge.backend.module.word.mapper;

import com.nudge.backend.module.word.entity.WordBook;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WordBookMapper {

    @Select("SELECT * FROM word_books WHERE id = #{id}")
    WordBook findById(@Param("id") Long id);

    @Select("SELECT * FROM word_books WHERE status = 1 ORDER BY sort_order")
    List<WordBook> findAllPublished();

    @Select("SELECT * FROM word_books ORDER BY sort_order")
    List<WordBook> findAll();

    @Insert("INSERT INTO word_books (name, description, cover_url, total_words, category, sort_order, status) " +
            "VALUES (#{name}, #{description}, #{coverUrl}, #{totalWords}, #{category}, #{sortOrder}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WordBook wordBook);

    int update(WordBook wordBook);

    @Delete("DELETE FROM word_books WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Update("UPDATE word_books SET total_words = (SELECT COUNT(*) FROM word_book_items WHERE word_book_id = #{id}) WHERE id = #{id}")
    int refreshWordCount(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM word_books")
    long countAll();

    /**
     * 查询用户当前正在学习的词书名称
     * 通过 user_word_books 表（is_current=1）关联 word_books 表获取词书名称
     * 如果用户没有选择当前词书，返回 null
     *
     * @param userId 用户ID
     * @return 当前词书名称，无则返回 null
     */
    @Select("SELECT wb.name FROM user_word_books uwb " +
            "JOIN word_books wb ON uwb.word_book_id = wb.id " +
            "WHERE uwb.user_id = #{userId} AND uwb.is_current = 1 " +
            "LIMIT 1")
    String findCurrentBookNameByUserId(@Param("userId") Long userId);
}
