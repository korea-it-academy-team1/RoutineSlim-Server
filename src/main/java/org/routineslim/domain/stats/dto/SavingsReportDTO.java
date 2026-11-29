package org.routineslim.domain.stats.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * 해지 절약 리포트 (앱: 마이 > 해지 절약 리포트 카드 → 리포트 보기).
 * 금액은 모두 월 환산 금액(원) 기준이다.
 *
 * @param month                 조회한 달 (yyyy-MM)
 * @param firstMonth            처음 해지한 달 (yyyy-MM). 해지한 구독이 없으면 null. 앱의 월 선택 시작점
 * @param monthSavedAmount      이 달에 해지한 구독의 월 환산 금액 합 (카드의 'N원 감량')
 * @param monthCanceledCount    이 달에 해지한 구독 수 (카드의 '정리한 구독 N개')
 * @param totalSavedAmount      이 달까지 아낀 돈. 구독마다 월 환산 금액 × 해지 후 지난 개월 수(해지한 달 포함)
 * @param yearlyProjectedAmount 이 달까지 해지한 구독을 1년 동안 안 내면 아끼는 돈 (월 환산 합 × 12)
 * @param beforeMonthlyTotal    이 달 해지 전 월 고정비 (afterMonthlyTotal + monthSavedAmount)
 * @param afterMonthlyTotal     이 달 말 기준으로 쓰고 있는 구독(이용 중·무료 체험)의 월 고정비
 * @param canceledSubscriptions 이 달에 해지한 구독 (최근 해지 순)
 */
public record SavingsReportDTO(
        String month,
        String firstMonth,
        int monthSavedAmount,
        int monthCanceledCount,
        int totalSavedAmount,
        int yearlyProjectedAmount,
        int beforeMonthlyTotal,
        int afterMonthlyTotal,
        List<CanceledSubscription> canceledSubscriptions
) {

    /**
     * @param monthlyAmount 월 환산 금액
     * @param canceledAt    해지 시각
     * @param savedSoFar    조회한 달까지 이 구독으로 아낀 돈
     */
    public record CanceledSubscription(
            UUID subscriptionId,
            String name,
            Long categoryId,
            int monthlyAmount,
            LocalDateTime canceledAt,
            int savedSoFar
    ) {
    }
}
