package org.routineslim.domain.stats.service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.routineslim.domain.stats.dto.SavingsReportDTO;
import org.routineslim.domain.subscription.entity.Subscription;
import org.routineslim.domain.subscription.entity.SubscriptionStatus;
import org.routineslim.domain.subscription.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

/**
 * 해지 절약 리포트. 새 테이블 없이 subscription 의 status·canceled_at·월 환산 금액으로 계산한다.
 *
 * 절약으로 보는 구독: 해지(CANCELED)했고, 삭제하지 않았고, 무료 체험 중에 해지하지 않은 것.
 * - 삭제(deleted_at)는 잘못 등록한 구독을 숨긴 것이라 해지가 아니다.
 * - 무료 체험 중 해지 = 체험 종료일(trial_end_date)이 있고 해지한 날이 그 날 이전(당일 포함).
 *   한 번도 돈을 내지 않았으니 아낀 돈이 아니다.
 * - 해지했다가 다시 구독하면 canceled_at 이 지워져서 자연히 빠진다.
 *
 * 아낀 돈은 '경과 개월 수'로 단순 계산한다: 월 환산 금액 × (해지한 달부터 조회한 달까지 개월 수, 해지한 달 포함).
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SavingsReportServiceImpl implements SavingsReportService {

    private final SubscriptionRepository subscriptionRepository;
    private final Clock clock;

    @Override
    public SavingsReportDTO getSavingsReport(UUID memberId, String month) {
        YearMonth thisMonth = YearMonth.now(clock);
        YearMonth target = parseMonth(month, thisMonth);
        // 이 달이 끝나는 시각 (다음 달 1일 0시). 이보다 앞이면 '이 달까지'
        LocalDateTime monthEnd = target.plusMonths(1).atDay(1).atStartOfDay();

        List<Subscription> subscriptions =
                subscriptionRepository.findByMemberIdAndDeletedAtIsNullOrderByNextBillingDateAscNameAsc(memberId);

        List<Subscription> saved = subscriptions.stream()
                .filter(SavingsReportServiceImpl::countsAsSaving)
                .toList();

        // 이 달까지 해지한 것 / 이 달에 해지한 것
        List<Subscription> savedUntilTarget = saved.stream()
                .filter(s -> s.getCanceledAt().isBefore(monthEnd))
                .toList();
        List<Subscription> savedInTarget = savedUntilTarget.stream()
                .filter(s -> YearMonth.from(s.getCanceledAt()).equals(target))
                .sorted(Comparator.comparing(Subscription::getCanceledAt).reversed())
                .toList();

        int monthSaved = sumMonthly(savedInTarget);
        int totalSaved = savedUntilTarget.stream().mapToInt(s -> savedSoFar(s, target)).sum();
        int yearlyProjected = sumMonthly(savedUntilTarget) * 12;

        int afterTotal = subscriptions.stream()
                .filter(s -> inUseAt(s, monthEnd))
                .mapToInt(Subscription::getMonthlyAmount)
                .sum();

        String firstMonth = saved.stream()
                .map(s -> YearMonth.from(s.getCanceledAt()))
                .min(Comparator.naturalOrder())
                .map(YearMonth::toString)
                .orElse(null);

        List<SavingsReportDTO.CanceledSubscription> items = savedInTarget.stream()
                .map(s -> new SavingsReportDTO.CanceledSubscription(
                        s.getId(),
                        s.getName(),
                        s.getCategoryId(),
                        s.getMonthlyAmount(),
                        s.getCanceledAt(),
                        savedSoFar(s, target)))
                .toList();

        return new SavingsReportDTO(
                target.toString(),
                firstMonth,
                monthSaved,
                savedInTarget.size(),
                totalSaved,
                yearlyProjected,
                afterTotal + monthSaved,
                afterTotal,
                items);
    }

    // ------------------------------------------------------------------------

    // 조회할 달 (형식: yyyy-MM, 비우면 이번 달, 미래 달은 안 됨)
    private static YearMonth parseMonth(String month, YearMonth thisMonth) {
        if (month == null || month.isBlank()) {
            return thisMonth;
        }
        YearMonth target;
        try {
            target = YearMonth.parse(month.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("조회할 달(month)은 yyyy-MM 형식이어야 합니다.");
        }
        if (target.isAfter(thisMonth)) {
            throw new IllegalArgumentException("아직 오지 않은 달은 조회할 수 없습니다.");
        }
        return target;
    }

    // 절약으로 보는 해지인지 (삭제한 구독은 조회에서 이미 빠져 있다)
    static boolean countsAsSaving(Subscription s) {
        return s.getStatus() == SubscriptionStatus.CANCELED
                && s.getCanceledAt() != null
                && !canceledDuringTrial(s);
    }

    // 무료 체험 중 해지 (체험 종료일 당일 포함)
    static boolean canceledDuringTrial(Subscription s) {
        LocalDate trialEnd = s.getTrialEndDate();
        return trialEnd != null && !s.getCanceledAt().toLocalDate().isAfter(trialEnd);
    }

    // 조회한 달까지 이 구독으로 아낀 돈 = 월 환산 금액 × 경과 개월 수 (해지한 달 포함)
    static int savedSoFar(Subscription s, YearMonth target) {
        long months = ChronoUnit.MONTHS.between(YearMonth.from(s.getCanceledAt()), target) + 1;
        return (int) (s.getMonthlyAmount() * Math.max(months, 0));
    }

    // 그 시각에 쓰고 있던 구독인지 (앱의 '이용 중' 기준과 같게 이용 중·무료 체험만 센다)
    static boolean inUseAt(Subscription s, LocalDateTime at) {
        if (!s.getCreatedAt().isBefore(at)) {
            return false; // 아직 등록 전
        }
        if (s.getCanceledAt() != null) {
            return !s.getCanceledAt().isBefore(at); // 그 뒤에 해지했으면 그때는 쓰고 있었다
        }
        return s.getStatus() == SubscriptionStatus.ACTIVE || s.getStatus() == SubscriptionStatus.TRIAL;
    }

    private static int sumMonthly(List<Subscription> subscriptions) {
        return subscriptions.stream().mapToInt(Subscription::getMonthlyAmount).sum();
    }
}
