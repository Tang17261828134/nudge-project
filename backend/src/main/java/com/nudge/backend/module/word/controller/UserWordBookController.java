package com.nudge.backend.module.word.controller;

import com.nudge.backend.common.result.R;
import com.nudge.backend.module.learning.mapper.UserWordStatusMapper;
import com.nudge.backend.module.word.dto.WordBookProgressVO;
import com.nudge.backend.module.word.entity.Word;
import com.nudge.backend.module.word.entity.WordBook;
import com.nudge.backend.module.word.service.WordBookService;
import com.nudge.backend.module.word.service.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 用户端词书API
 */
@RestController
@RequestMapping("/api/v1/word-books")
@RequiredArgsConstructor
public class UserWordBookController {

    private final WordBookService wordBookService;
    private final WordService wordService;
    private final UserWordStatusMapper userWordStatusMapper;

    @GetMapping
    public R<List<WordBook>> listPublished() {
        return R.ok(wordBookService.findAllPublished());
    }

    @GetMapping("/{id}")
    public R<WordBook> detail(@PathVariable Long id) {
        return R.ok(wordBookService.findById(id));
    }

    @GetMapping("/{id}/words")
    public R<List<Word>> getBookWords(@PathVariable Long id) {
        return R.ok(wordService.findByBookId(id));
    }

    @GetMapping("/{id}/progress")
    public R<WordBookProgressVO> getProgress(Authentication auth, @PathVariable Long id) {
        Long userId = (Long) auth.getPrincipal();
        WordBook book = wordBookService.findById(id);

        WordBookProgressVO vo = new WordBookProgressVO();
        vo.setBookId(book.getId());
        vo.setBookName(book.getName());
        vo.setTotalWords(book.getTotalWords());

        int learned = userWordStatusMapper.countByUserAndBook(userId, id);
        vo.setLearnedCount(learned);

        List<Map<String, Object>> masteryStats = userWordStatusMapper.countByMasteryLevel(userId, id);
        int masteredCount = 0;
        for (Map<String, Object> stat : masteryStats) {
            Integer level = (Integer) stat.get("mastery_level");
            Long count = (Long) stat.get("cnt");
            if (level != null && level == 3) {
                masteredCount = count.intValue();
            }
        }
        vo.setMasteredCount(masteredCount);
        vo.setNewCount(book.getTotalWords() - learned);
        vo.setProgressPercent(book.getTotalWords() > 0 ?
                Math.round((double) learned / book.getTotalWords() * 1000) / 10.0 : 0);

        return R.ok(vo);
    }
}
