package org.routineslim.domain.subscription.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class PaymentCatchUpServiceTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");
    private static final UUID MEMBER = UUID.fromString("019a3c2e-0000-7000-8000-000000000101");

    private final PaymentRecordService recordService = mock(PaymentRecordService.class);

    private static Clock at(String instant) {
        return Clock.fixed(Instant.parse(instant), SEOUL);
    }

    @Test
    void 같은_날에는_한_번만_채운다() {
        PaymentCatchUpService service = new PaymentCatchUpService(recordService, at("2026-11-29T01:00:00Z"));

        service.catchUpOncePerDay(MEMBER);
        service.catchUpOncePerDay(MEMBER);

        verify(recordService, times(1)).recordDuePayments(MEMBER);
    }

    @Test
    void 날짜가_바뀌면_다시_채운다() {
        Clock clock = mock(Clock.class);
        when(clock.getZone()).thenReturn(SEOUL);
        when(clock.instant())
                .thenReturn(Instant.parse("2026-11-29T01:00:00Z"))  // 11-29 10:00 (한국)
                .thenReturn(Instant.parse("2026-11-29T14:00:00Z"))  // 11-29 23:00
                .thenReturn(Instant.parse("2026-11-29T15:10:00Z")); // 11-30 00:10
        PaymentCatchUpService service = new PaymentCatchUpService(recordService, clock);

        service.catchUpOncePerDay(MEMBER);
        service.catchUpOncePerDay(MEMBER);
        service.catchUpOncePerDay(MEMBER);

        verify(recordService, times(2)).recordDuePayments(MEMBER);
    }

    @Test
    void 회원마다_따로_센다() {
        PaymentCatchUpService service = new PaymentCatchUpService(recordService, at("2026-11-29T01:00:00Z"));
        UUID other = UUID.randomUUID();

        service.catchUpOncePerDay(MEMBER);
        service.catchUpOncePerDay(other);

        verify(recordService, times(1)).recordDuePayments(MEMBER);
        verify(recordService, times(1)).recordDuePayments(other);
    }

    @Test
    void 실패하면_요청을_막지_않고_다음에_다시_시도한다() {
        when(recordService.recordDuePayments(any())).thenThrow(new RuntimeException("DB 오류")).thenReturn(0);
        PaymentCatchUpService service = new PaymentCatchUpService(recordService, at("2026-11-29T01:00:00Z"));

        service.catchUpOncePerDay(MEMBER); // 예외가 밖으로 나오지 않는다
        service.catchUpOncePerDay(MEMBER);

        verify(recordService, times(2)).recordDuePayments(MEMBER);
    }

    @Test
    void 회원_ID_가_없으면_아무것도_하지_않는다() {
        PaymentCatchUpService service = new PaymentCatchUpService(recordService, at("2026-11-29T01:00:00Z"));

        service.catchUpOncePerDay(null);

        verify(recordService, never()).recordDuePayments(any());
    }
}
