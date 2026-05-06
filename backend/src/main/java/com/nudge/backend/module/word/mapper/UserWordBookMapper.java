package com.nudge.backend.module.word.mapper;

import org.apache.ibatis.annotations.*;

@Mapper
public interface UserWordBookMapper {

    /** 将用户所有词书的 is_current 设为 0 */
    @Update("UPDATE user_word_books SET is_current = 0 WHERE user_id = #{userId}")
    int resetCurrent(@Param("userId") Long userId);

    /** 查询用户是否已选择过某本词书 */
    @Select("SELECT COUNT(*) FROM user_word_books WHERE user_id = #{userId} AND word_book_id = #{wordBookId}")
    int countByUserAndBook(@Param("userId") Long userId, @Param("wordBookId") Long wordBookId);

    /** 将已有记录设为当前词书 */
    @Update("UPDATE user_word_books SET is_current = 1 WHERE user_id = #{userId} AND word_book_id = #{wordBookId}")
    int setCurrentByUserAndBook(@Param("userId") Long userId, @Param("wordBookId") Long wordBookId);

    /** 插入一条新的当前词书记录 */
    @Insert("INSERT INTO user_word_books (user_id, word_book_id, is_current) VALUES (#{userId}, #{wordBookId}, 1)")
    int insertCurrent(@Param("userId") Long userId, @Param("wordBookId") Long wordBookId);

    /** 查询用户当前词书ID，无则返回 null */
    @Select("SELECT word_book_id FROM user_word_books WHERE user_id = #{userId} AND is_current = 1 LIMIT 1")
    Long findCurrentBookIdByUserId(@Param("userId") Long userId);
}
