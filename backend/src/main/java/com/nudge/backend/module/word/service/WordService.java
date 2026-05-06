package com.nudge.backend.module.word.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.nudge.backend.common.exception.BizException;
import com.nudge.backend.common.exception.ErrorCode;
import com.nudge.backend.common.result.PageResult;
import com.nudge.backend.module.word.dto.WordRequest;
import com.nudge.backend.module.word.entity.Word;
import com.nudge.backend.module.word.entity.WordBookItem;
import com.nudge.backend.module.word.mapper.WordBookItemMapper;
import com.nudge.backend.module.word.mapper.WordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WordService {

    private final WordMapper wordMapper;
    private final WordBookItemMapper wordBookItemMapper;

    public Word findById(Long id) {
        Word word = wordMapper.findById(id);
        if (word == null) {
            throw new BizException(ErrorCode.WORD_NOT_FOUND);
        }
        return word;
    }

    public PageResult<Word> findByCondition(String keyword, Integer stage, int page, int pageSize, String sortField, String sortOrder) {
        PageHelper.startPage(page, pageSize);
        List<Word> list = wordMapper.findByCondition(keyword, stage);

        if (sortField != null && !sortField.isEmpty() && sortOrder != null && !sortOrder.isEmpty()) {
            list = sortWords(list, sortField, sortOrder);
        }

        PageInfo<Word> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo.getList(), pageInfo.getTotal(), page, pageSize);
    }

    public Word create(WordRequest request) {
        Word existing = wordMapper.findBySpelling(request.getSpelling());
        if (existing != null) {
            throw new BizException(ErrorCode.WORD_DUPLICATE);
        }

        Word word = new Word();
        word.setSpelling(request.getSpelling());
        word.setPhoneticUk(request.getPhoneticUk() != null ? request.getPhoneticUk() : "");
        word.setPhoneticUs(request.getPhoneticUs() != null ? request.getPhoneticUs() : "");
        word.setMeanings(request.getMeanings());
        word.setExampleSentences(request.getExampleSentences());
        word.setAudioUkUrl(request.getAudioUkUrl() != null ? request.getAudioUkUrl() : "");
        word.setAudioUsUrl(request.getAudioUsUrl() != null ? request.getAudioUsUrl() : "");
        word.setTags(request.getTags() != null ? request.getTags() : "");
        word.setStage(request.getStage() != null ? request.getStage() : 0);
        word.setEasinessFactor(request.getEasinessFactor() != null ? request.getEasinessFactor() : new BigDecimal("2.50"));
        wordMapper.insert(word);
        return word;
    }

    public void update(Long id, WordRequest request) {
        Word word = findById(id);
        word.setSpelling(request.getSpelling());
        word.setPhoneticUk(request.getPhoneticUk() != null ? request.getPhoneticUk() : "");
        word.setPhoneticUs(request.getPhoneticUs() != null ? request.getPhoneticUs() : "");
        word.setMeanings(request.getMeanings());
        word.setExampleSentences(request.getExampleSentences());
        word.setAudioUkUrl(request.getAudioUkUrl() != null ? request.getAudioUkUrl() : "");
        word.setAudioUsUrl(request.getAudioUsUrl() != null ? request.getAudioUsUrl() : "");
        word.setTags(request.getTags() != null ? request.getTags() : "");
        if (request.getStage() != null) {
            word.setStage(request.getStage());
        }
        if (request.getEasinessFactor() != null) {
            word.setEasinessFactor(request.getEasinessFactor());
        }
        wordMapper.update(word);
    }

    public void delete(Long id) {
        findById(id);
        wordMapper.deleteById(id);
    }

    public List<Word> findByBookId(Long bookId) {
        return wordMapper.findByBookId(bookId);
    }

    public PageResult<Word> findByBookIdWithPage(Long bookId, int page, int pageSize, String sortField, String sortOrder) {
        List<Word> allWords = wordMapper.findByBookId(bookId);
        int total = allWords.size();

        if (total == 0) {
            return PageResult.of(Collections.emptyList(), 0, page, pageSize);
        }

        if (sortField != null && !sortField.isEmpty() && sortOrder != null && !sortOrder.isEmpty()) {
            allWords = sortWords(allWords, sortField, sortOrder);
        }

        int fromIndex = (page - 1) * pageSize;
        int toIndex = Math.min(fromIndex + pageSize, total);

        if (fromIndex >= total) {
            return PageResult.of(Collections.emptyList(), total, page, pageSize);
        }

        List<Word> pageWords = allWords.subList(fromIndex, toIndex);
        return PageResult.of(pageWords, total, page, pageSize);
    }

    private List<Word> sortWords(List<Word> words, String sortField, String sortOrder) {
        Comparator<Word> comparator;

        switch (sortField) {
            case "spelling":
                comparator = Comparator.comparing(Word::getSpelling, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "stage":
                comparator = Comparator.comparing(Word::getStage, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "easinessFactor":
                comparator = Comparator.comparing(Word::getEasinessFactor, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            case "nextReviewAt":
                comparator = Comparator.comparing(Word::getNextReviewAt, Comparator.nullsLast(Comparator.naturalOrder()));
                break;
            default:
                return words;
        }

        if ("descending".equals(sortOrder)) {
            comparator = comparator.reversed();
        }

        return words.stream().sorted(comparator).collect(Collectors.toList());
    }

    public long countAll() {
        return wordMapper.countAll();
    }
}
