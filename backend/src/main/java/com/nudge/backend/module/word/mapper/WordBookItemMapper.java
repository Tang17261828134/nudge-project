package com.nudge.backend.module.word.mapper;

import com.nudge.backend.module.word.entity.WordBookItem;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WordBookItemMapper {

    @Insert("INSERT IGNORE INTO word_book_items (word_book_id, word_id, sort_order) VALUES (#{wordBookId}, #{wordId}, #{sortOrder})")
    int insert(WordBookItem item);

    @Delete("DELETE FROM word_book_items WHERE word_book_id = #{bookId} AND word_id = #{wordId}")
    int delete(@Param("bookId") Long bookId, @Param("wordId") Long wordId);

    @Delete("DELETE FROM word_book_items WHERE word_book_id = #{bookId}")
    int deleteByBookId(@Param("bookId") Long bookId);

    @Select("SELECT * FROM word_book_items WHERE word_book_id = #{bookId} ORDER BY sort_order")
    List<WordBookItem> findByBookId(@Param("bookId") Long bookId);

    @Select("SELECT COUNT(*) FROM word_book_items WHERE word_book_id = #{bookId}")
    int countByBookId(@Param("bookId") Long bookId);

    int batchInsert(@Param("list") List<WordBookItem> items);

    List<WordBookItem> findByBookIdWithPage(@Param("bookId") Long bookId, @Param("offset") int offset, @Param("limit") int limit);
}
