package org.routineslim.domain.subscription.service;

import java.util.UUID;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 이미 로그인된 채로 앱·웹을 켰을 때 밀린 청구 기록을 채운다.
 * 앱·웹은 로그인하면 모든 API 요청에 X-Member-Id 헤더를 붙이므로, 그 회원의 첫 요청에서 하루 한 번 실행된다.
 * 헤더가 없거나 UUID 가 아니면 그냥 지나간다 (헤더 검사는 각 컨트롤러가 그대로 한다).
 */
@Component
@RequiredArgsConstructor
public class PaymentCatchUpInterceptor implements HandlerInterceptor {

    private static final String MEMBER_ID_HEADER = "X-Member-Id";

    private final PaymentCatchUpService paymentCatchUpService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String header = request.getHeader(MEMBER_ID_HEADER);
        if (header != null && !header.isBlank()) {
            try {
                paymentCatchUpService.catchUpOncePerDay(UUID.fromString(header.trim()));
            } catch (IllegalArgumentException ignored) {
                // UUID 형식이 아니면 컨트롤러가 400 으로 안내한다
            }
        }
        return true;
    }
}
