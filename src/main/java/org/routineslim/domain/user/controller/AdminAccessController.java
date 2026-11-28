package org.routineslim.domain.user.controller;

import lombok.RequiredArgsConstructor;
import org.routineslim.domain.user.service.AdminChecker;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

// 관리자 여부 확인. 웹(App.jsx)이 로그인 후 이 값으로 관리자 메뉴를 보여 준다
@RestController
@RequiredArgsConstructor
public class AdminAccessController {

    private final AdminChecker adminChecker;

    // 예) GET /api/v1/community/moderation → {"admin": true}
    @GetMapping("/api/v1/community/moderation")
    public ResponseEntity<Map<String, Boolean>> getModerationAccess(
            @RequestHeader("X-Member-Id") UUID memberId
    ) {
        return ResponseEntity.ok(Map.of("admin", adminChecker.isAdmin(memberId)));
    }
}
