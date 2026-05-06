package com.nudge.backend.module.word.controller;

import com.nudge.backend.common.result.PageResult;
import com.nudge.backend.common.result.R;
import com.nudge.backend.module.word.dto.WordRequest;
import com.nudge.backend.module.word.entity.Word;
import com.nudge.backend.module.word.service.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/v1/admin/words")
@RequiredArgsConstructor
public class WordController {

    private final WordService wordService;

    @GetMapping
    public R<PageResult<Word>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer stage,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String sortField,
            @RequestParam(required = false) String sortOrder) {
        return R.ok(wordService.findByCondition(keyword, stage, page, pageSize, sortField, sortOrder));
    }

    @GetMapping("/{id}")
    public R<Word> detail(@PathVariable Long id) {
        return R.ok(wordService.findById(id));
    }

    @PostMapping
    public R<Word> create(@Valid @RequestBody WordRequest request) {
        return R.ok(wordService.create(request));
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @Valid @RequestBody WordRequest request) {
        wordService.update(id, request);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        wordService.delete(id);
        return R.ok();
    }
}
