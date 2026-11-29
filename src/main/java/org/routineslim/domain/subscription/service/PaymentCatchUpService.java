package org.routineslim.domain.subscription.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 로그인·앱 실행 때 그 회원의 밀린 청구 기록을 채운다 (회원마다 하루 한 번).
 *
 * - 로그인: AuthController 가 로그인 성공 직후 부른다.
 * - 이미 로그인된 채로 앱·웹을 켰을 때: 첫 API 요청(X-Member-Id 헤더)에서 PaymentCatchUpInterceptor 가 부른다.
 *
 * 웹 대시보드처럼 여러 요청이 동시에 와도 한 번만 실행하고, 나머지 요청은 끝날 때까지 기다린다
 * (ConcurrentHashMap.compute 가 같은 회원 키에 대해 순서대로 실행된다). 그래서 첫 화면부터 채워진 값을 받는다.
 * 실패해도 로그인·API 요청은 막지 않고, 다음 요청에서 다시 시도한다.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentCatchUpService {

    private final PaymentRecordService paymentRecordService;
    private final Clock clock;

    /** 회원별 마지막으로 채운 날. 서버를 다시 켜면 비워지므로 첫 요청에서 한 번 더 확인한다 */
    private final Map<UUID, LocalDate> lastCaughtUp = new ConcurrentHashMap<>();

    public void catchUpOncePerDay(UUID memberId) {
        if (memberId == null) {
            return;
        }
        LocalDate today = LocalDate.now(clock);
        if (today.equals(lastCaughtUp.get(memberId))) {
            return; // 오늘 이미 채움 (대부분의 요청은 여기서 끝난다)
        }
        lastCaughtUp.compute(memberId, (id, last) -> {
            if (today.equals(last)) {
                return last; // 기다리는 사이 다른 요청이 채웠다
            }
            try {
                paymentRecordService.recordDuePayments(id);
                return today;
            } catch (RuntimeException e) {
                log.warn("밀린 청구 기록 채우기 실패: 회원 {} ({})", id, e.getMessage());
                return last;
            }
        });
    }
}
