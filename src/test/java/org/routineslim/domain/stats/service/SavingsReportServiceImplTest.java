package org.routineslim.domain.stats.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.routineslim.domain.stats.dto.SavingsReportDTO;
import org.routineslim.domain.subscription.entity.BillingCycle;
import org.routineslim.domain.subscription.entity.Subscription;
import org.routineslim.domain.subscription.entity.SubscriptionStatus;
import org.routineslim.domain.subscription.repository.SubscriptionRepository;

class SavingsReportServiceImplTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final UUID MEMBER = UUID.randomUUID();
    // 오늘: 2026-11-28
    private static final Clock CLOCK = Clock.fixed(
            LocalDateTime.of(2026, 11, 28, 12, 0).atZone(SEOUL).toInstant(), SEOUL);

    private final SubscriptionRepository repository = mock(SubscriptionRepository.class);
    private final SavingsReportServiceImpl service = new SavingsReportServiceImpl(repository, CLOCK);

    // 구독 1건. canceledAt 이 있으면 그 시각에 해지한다
    private static Subscription subscription(String name, int amount, LocalDateTime createdAt,
                                             LocalDate trialEndDate, LocalDateTime canceledAt) {
        Subscription.Details details = new Subscription.Details(name, 1L, null, null, amount, "KRW",
                BillingCycle.MONTHLY, 1, createdAt.toLocalDate(), trialEndDate, true, null, null);
        SubscriptionStatus status = trialEndDate != null ? SubscriptionStatus.TRIAL : SubscriptionStatus.ACTIVE;
        Subscription s = Subscription.create(UUID.randomUUID(), MEMBER, details, status,
                createdAt.toLocalDate(), createdAt);
        if (canceledAt != null) {
            s.changeStatus(SubscriptionStatus.CANCELED, null, canceledAt.toLocalDate(), canceledAt);
        }
        return s;
    }

    private void given(Subscription... subscriptions) {
        when(repository.findByMemberIdAndDeletedAtIsNullOrderByNextBillingDateAscNameAsc(MEMBER))
                .thenReturn(List.of(subscriptions));
    }

    @Test
    void 이번_달_해지와_누적_절약을_경과_개월로_계산한다() {
        LocalDateTime created = LocalDateTime.of(2026, 8, 1, 9, 0);
        given(
                // 9월 해지 → 11월까지 3개월
                subscription("넷플릭스", 17_000, created, null, LocalDateTime.of(2026, 9, 10, 9, 0)),
                // 11월 해지 → 1개월
                subscription("멜론", 10_900, created, null, LocalDateTime.of(2026, 11, 3, 9, 0)),
                // 이용 중
                subscription("유튜브", 14_900, created, null, null));

        SavingsReportDTO report = service.getSavingsReport(MEMBER, null);

        assertEquals("2026-11", report.month());
        assertEquals("2026-09", report.firstMonth());
        assertEquals(10_900, report.monthSavedAmount());
        assertEquals(1, report.monthCanceledCount());
        assertEquals(17_000 * 3 + 10_900, report.totalSavedAmount());
        assertEquals((17_000 + 10_900) * 12, report.yearlyProjectedAmount());
        assertEquals(14_900, report.afterMonthlyTotal());
        assertEquals(14_900 + 10_900, report.beforeMonthlyTotal());
        assertEquals("멜론", report.canceledSubscriptions().get(0).name());
    }

    @Test
    void 지난_달을_고르면_그_달_기준으로_계산한다() {
        LocalDateTime created = LocalDateTime.of(2026, 8, 1, 9, 0);
        given(
                subscription("넷플릭스", 17_000, created, null, LocalDateTime.of(2026, 9, 10, 9, 0)),
                // 11월 해지라 10월에는 쓰고 있었다
                subscription("멜론", 10_900, created, null, LocalDateTime.of(2026, 11, 3, 9, 0)));

        SavingsReportDTO report = service.getSavingsReport(MEMBER, "2026-10");

        assertEquals(0, report.monthCanceledCount());
        assertEquals(17_000 * 2, report.totalSavedAmount());
        assertEquals(10_900, report.afterMonthlyTotal());
    }

    @Test
    void 무료_체험_중_해지는_절약으로_보지_않는다() {
        LocalDateTime created = LocalDateTime.of(2026, 11, 1, 9, 0);
        given(subscription("왓챠", 12_900, created, LocalDate.of(2026, 11, 30),
                LocalDateTime.of(2026, 11, 20, 9, 0)));

        SavingsReportDTO report = service.getSavingsReport(MEMBER, null);

        assertEquals(0, report.monthCanceledCount());
        assertEquals(0, report.totalSavedAmount());
        assertNull(report.firstMonth());
    }

    @Test
    void 체험이_끝난_뒤_해지는_절약이다() {
        LocalDateTime created = LocalDateTime.of(2026, 10, 1, 9, 0);
        given(subscription("왓챠", 12_900, created, LocalDate.of(2026, 10, 31),
                LocalDateTime.of(2026, 11, 5, 9, 0)));

        assertEquals(12_900, service.getSavingsReport(MEMBER, null).monthSavedAmount());
    }

    @Test
    void 미래_달이나_잘못된_형식은_400() {
        given();
        assertThrows(IllegalArgumentException.class, () -> service.getSavingsReport(MEMBER, "2026-12"));
        assertThrows(IllegalArgumentException.class, () -> service.getSavingsReport(MEMBER, "2026/11"));
    }
}
