package org.routineslim.domain.support.controller;

import lombok.RequiredArgsConstructor;
import org.routineslim.domain.support.dto.SupportContentDTO;
import org.routineslim.domain.support.dto.SupportContentRequestDTO;
import org.routineslim.domain.support.entity.ContentKind;
import org.routineslim.domain.support.service.SupportContentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

// 관리자 공지사항·FAQ 관리 (member.role = ADMIN 만, 아니면 403)
// 주소는 웹 관리자 화면(adminApi.js)의 /api/v1/admin/content/{notice|faq} 에 맞췄다
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/admin/content/{kind}")
public class AdminContentController {

    private final SupportContentService supportContentService;

    // 비공개 포함 목록. 예) GET /api/v1/admin/content/notice
    @GetMapping
    public ResponseEntity<List<SupportContentDTO>> getContents(
            @RequestHeader("X-Member-Id") UUID memberId,
            @PathVariable("kind") String kind
    ) {
        return ResponseEntity.ok(supportContentService.getContentsForAdmin(memberId, parseKind(kind)));
    }

    // 1건 (비공개 포함, 수정 화면용). 예) GET /api/v1/admin/content/notice/1
    @GetMapping("/{id}")
    public ResponseEntity<SupportContentDTO> getContent(
            @RequestHeader("X-Member-Id") UUID memberId,
            @PathVariable("kind") String kind,
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(supportContentService.getContentForAdmin(memberId, parseKind(kind), id));
    }

    // 작성 → 201. 예) POST /api/v1/admin/content/notice  {"title":"...","category":"이용 안내","content":"...","published":true}
    @PostMapping
    public ResponseEntity<SupportContentDTO> createContent(
            @RequestHeader("X-Member-Id") UUID memberId,
            @PathVariable("kind") String kind,
            @RequestBody SupportContentRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(supportContentService.createContent(memberId, parseKind(kind), request));
    }

    // 수정. 예) PUT /api/v1/admin/content/notice/1
    @PutMapping("/{id}")
    public ResponseEntity<SupportContentDTO> updateContent(
            @RequestHeader("X-Member-Id") UUID memberId,
            @PathVariable("kind") String kind,
            @PathVariable("id") Long id,
            @RequestBody SupportContentRequestDTO request
    ) {
        return ResponseEntity.ok(supportContentService.updateContent(memberId, parseKind(kind), id, request));
    }

    // 삭제 → 204. 예) DELETE /api/v1/admin/content/notice/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteContent(
            @RequestHeader("X-Member-Id") UUID memberId,
            @PathVariable("kind") String kind,
            @PathVariable("id") Long id
    ) {
        supportContentService.deleteContent(memberId, parseKind(kind), id);
        return ResponseEntity.noContent().build();
    }

    // 주소의 notice / faq → 종류
    private ContentKind parseKind(String kind) {
        return switch (kind) {
            case "notice" -> ContentKind.NOTICE;
            case "faq" -> ContentKind.FAQ;
            default -> throw new IllegalArgumentException("콘텐츠 종류는 notice, faq 중 하나여야 합니다.");
        };
    }
}
