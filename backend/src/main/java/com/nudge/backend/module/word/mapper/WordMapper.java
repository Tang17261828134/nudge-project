package com.nudge.backend.module.word.mapper;

import com.nudge.backend.module.word.entity.Word;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WordMapper {

    @Select("SELECT * FROM words WHERE id = #{id}")
    Word findById(@Param("id") Long id);

    @Select("SELECT * FROM words WHERE spelling = #{spelling} LIMIT 1")
    Word findBySpelling(@Param("spelling") String spelling);

    @Insert("INSERT INTO words (spelling, phonetic_uk, phonetic_us, meanings, example_sentences, " +
            "audio_uk_url, audio_us_url, tags, stage, easiness_factor) VALUES " +
            "(#{spelling}, #{phoneticUk}, #{phoneticUs}, #{meanings}, #{exampleSentences}, " +
            "#{audioUkUrl}, #{audioUsUrl}, #{tags}, #{stage}, #{easinessFactor})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Word word);

    int update(Word word);

    @Delete("DELETE FROM words WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    List<Word> findByCondition(@Param("keyword") String keyword, @Param("stage") Integer stage);

    @Select("SELECT COUNT(*) FROM words")
    long countAll();

    @Select("SELECT w.* FROM words w INNER JOIN word_book_items wbi ON w.id = wbi.word_id " +
            "WHERE wbi.word_book_id = #{bookId} ORDER BY wbi.sort_order")
    List<Word> findByBookId(@Param("bookId") Long bookId);

    List<Word> findByIds(@Param("ids") List<Long> ids);

    // 获取用户在某词书中还未学习的新词
    @Select("SELECT w.* FROM words w " +
            "INNER JOIN word_book_items wbi ON w.id = wbi.word_id " +
            "WHERE wbi.word_book_id = #{bookId} " +
            "AND w.id NOT IN (SELECT word_id FROM user_word_status WHERE user_id = #{userId} AND word_book_id = #{bookId}) " +
            "ORDER BY wbi.sort_order LIMIT #{limit}")
    List<Word> findNewWordsForUser(@Param("userId") Long userId, @Param("bookId") Long bookId, @Param("limit") int limit);

    // 批量插入用 XML
    int batchInsert(@Param("list") List<Word> words);
}
