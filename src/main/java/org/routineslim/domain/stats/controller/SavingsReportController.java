package org.routineslim.domain.stats.controller;

import java.util.UUID;

import org.routineslim.domain.stats.dto.SavingsReportDTO;
import org.routineslim.domain.stats.service.SavingsReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

// 해지 절약 리포트 (앱: 마이 > 해지 절약 리포트 카드, 리포트 보기 화면)
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reports")
public class SavingsReportController {

    private final SavingsReportService savingsReportService;

    // 예) GET /api/v1/reports/savings?month=2026-11  (month 를 빼면 이번 달)
    @GetMapping("/savings")
    public ResponseEntity<SavingsReportDTO> getSavingsReport(
            @RequestHeader("X-Member-Id") UUID memberId,
            @RequestParam(value = "month", required = false) String month
    ) {
        return ResponseEntity.ok(savingsReportService.getSavingsReport(memberId, month));
    }
}
