package org.routineslim.domain.stats.service;

import java.util.UUID;

import org.routineslim.domain.stats.dto.SavingsReportDTO;

public interface SavingsReportService {

    // 해지 절약 리포트 (month 가 비면 이번 달)
    SavingsReportDTO getSavingsReport(UUID memberId, String month);
}
