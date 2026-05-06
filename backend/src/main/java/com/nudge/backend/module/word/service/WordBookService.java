package com.nudge.backend.module.word.service;

import com.nudge.backend.common.exception.BizException;
import com.nudge.backend.common.exception.ErrorCode;
import com.nudge.backend.module.word.dto.WordBookRequest;
import com.nudge.backend.module.word.entity.WordBook;
import com.nudge.backend.module.word.entity.WordBookItem;
import com.nudge.backend.module.word.mapper.WordBookItemMapper;
import com.nudge.backend.module.word.mapper.WordBookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WordBookService {

    private final WordBookMapper wordBookMapper;
    private final WordBookItemMapper wordBookItemMapper;

    public WordBook findById(Long id) {
        WordBook book = wordBookMapper.findById(id);
        if (book == null) {
            throw new BizException(ErrorCode.WORD_BOOK_NOT_FOUND);
        }
        return book;
    }

    public List<WordBook> findAllPublished() {
        return wordBookMapper.findAllPublished();
    }

    public List<WordBook> findAll() {
        return wordBookMapper.findAll();
    }

    public WordBook create(WordBookRequest request) {
        WordBook book = new WordBook();
        book.setName(request.getName());
        book.setDescription(request.getDescription() != null ? request.getDescription() : "");
        book.setCoverUrl(request.getCoverUrl() != null ? request.getCoverUrl() : "");
        book.setCategory(request.getCategory() != null ? request.getCategory() : "");
        book.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        book.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        book.setTotalWords(0);
        wordBookMapper.insert(book);
        return book;
    }

    public void update(Long id, WordBookRequest request) {
        WordBook book = findById(id);
        book.setName(request.getName());
        book.setDescription(request.getDescription() != null ? request.getDescription() : "");
        book.setCoverUrl(request.getCoverUrl() != null ? request.getCoverUrl() : "");
        book.setCategory(request.getCategory() != null ? request.getCategory() : "");
        book.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : book.getSortOrder());
        book.setStatus(request.getStatus() != null ? request.getStatus() : book.getStatus());
        wordBookMapper.update(book);
    }

    @Transactional
    public void delete(Long id) {
        findById(id);
        wordBookItemMapper.deleteByBookId(id);
        wordBookMapper.deleteById(id);
    }

    @Transactional
    public void addWordsToBook(Long bookId, List<Long> wordIds) {
        findById(bookId);
        int currentCount = wordBookItemMapper.countByBookId(bookId);
        for (int i = 0; i < wordIds.size(); i++) {
            WordBookItem item = new WordBookItem();
            item.setWordBookId(bookId);
            item.setWordId(wordIds.get(i));
            item.setSortOrder(currentCount + i + 1);
            wordBookItemMapper.insert(item);
        }
        wordBookMapper.refreshWordCount(bookId);
    }

    @Transactional
    public void removeWordFromBook(Long bookId, Long wordId) {
        wordBookItemMapper.delete(bookId, wordId);
        wordBookMapper.refreshWordCount(bookId);
    }

    @Transactional
    public void clearAllWords(Long bookId) {
        findById(bookId);
        wordBookItemMapper.deleteByBookId(bookId);
        wordBookMapper.refreshWordCount(bookId);
    }
}
