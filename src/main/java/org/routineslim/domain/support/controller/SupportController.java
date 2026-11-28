package org.routineslim.domain.support.controller;

import lombok.RequiredArgsConstructor;
import org.routineslim.domain.support.dto.SupportContentDTO;
import org.routineslim.domain.support.entity.ContentKind;
import org.routineslim.domain.support.service.SupportContentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 고객센터 공지사항·FAQ 조회 (공개된 것만)
// 주소는 웹(supportApi.js)의 /api/v1/support/{notices|faqs} 에 맞췄다
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/support")
public class SupportController {

    private final SupportContentService supportContentService;

    // 예) GET /api/v1/support/notices
    @GetMapping("/notices")
    public ResponseEntity<List<SupportContentDTO>> getNotices() {
        return ResponseEntity.ok(supportContentService.getPublishedContents(ContentKind.NOTICE));
    }

    // 예) GET /api/v1/support/notices/1
    @GetMapping("/notices/{id}")
    public ResponseEntity<SupportContentDTO> getNotice(@PathVariable("id") Long id) {
        return ResponseEntity.ok(supportContentService.getPublishedContent(ContentKind.NOTICE, id));
    }

    // 예) GET /api/v1/support/faqs
    @GetMapping("/faqs")
    public ResponseEntity<List<SupportContentDTO>> getFaqs() {
        return ResponseEntity.ok(supportContentService.getPublishedContents(ContentKind.FAQ));
    }
}
