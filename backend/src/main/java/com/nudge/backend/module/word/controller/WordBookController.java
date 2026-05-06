package com.nudge.backend.module.word.controller;

import com.nudge.backend.common.result.PageResult;
import com.nudge.backend.common.result.R;
import com.nudge.backend.module.word.dto.WordBookRequest;
import com.nudge.backend.module.word.entity.Word;
import com.nudge.backend.module.word.entity.WordBook;
import com.nudge.backend.module.word.service.WordBookService;
import com.nudge.backend.module.word.service.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin/word-books")
@RequiredArgsConstructor
public class WordBookController {

    private final WordBookService wordBookService;
    private final WordService wordService;

    @GetMapping
    public R<List<WordBook>> list() {
        return R.ok(wordBookService.findAll());
    }

    @GetMapping("/{id}")
    public R<WordBook> detail(@PathVariable Long id) {
        return R.ok(wordBookService.findById(id));
    }

    @PostMapping
    public R<WordBook> create(@Valid @RequestBody WordBookRequest request) {
        return R.ok(wordBookService.create(request));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody WordBookRequest request) {
        wordBookService.update(id, request);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        wordBookService.delete(id);
        return R.ok();
    }

    @GetMapping("/{id}/words")
    public R<PageResult<Word>> getBookWords(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder) {
        return R.ok(wordService.findByBookIdWithPage(id, page, pageSize, sortField, sortOrder));
    }

    @PostMapping("/{id}/words")
    public R<Void> addWords(@PathVariable Long id, @RequestBody Map<String, List<Long>> body) {
        wordBookService.addWordsToBook(id, body.get("wordIds"));
        return R.ok();
    }

    @DeleteMapping("/{bookId}/words/{wordId}")
    public R<Void> removeWord(@PathVariable Long bookId, @PathVariable Long wordId) {
        wordBookService.removeWordFromBook(bookId, wordId);
        return R.ok();
    }

    @DeleteMapping("/{id}/words")
    public R<Void> clearAllWords(@PathVariable Long id) {
        wordBookService.clearAllWords(id);
        return R.ok();
    }
}
