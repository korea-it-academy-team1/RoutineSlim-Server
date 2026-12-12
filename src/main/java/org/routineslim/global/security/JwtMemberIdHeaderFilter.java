package org.routineslim.global.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * [JWT 로그인 - 권기쁨] access token 의 회원 식별자를 X-Member-Id 헤더로 넘겨 주는 필터.
 *
 * <p>컨트롤러 13곳(48군데)이 1번 방식 때처럼 {@code @RequestHeader("X-Member-Id") UUID memberId} 로 회원을 받는다.
 * 이걸 모두 {@code @AuthenticationPrincipal Jwt} 로 바꾸는 대신, 토큰 검사가 끝난 뒤 이 필터가
 * 토큰의 subject(회원 UUID)를 X-Member-Id 헤더 값으로 바꿔 끼운다. 컨트롤러는 고칠 것이 없다.
 *
 * <p>보안: 클라이언트가 보낸 X-Member-Id 는 <b>항상 버린다</b>. 헤더 값은 서명이 확인된 토큰에서만 나온다.
 * 로그인 없이 여는 API(/auth/login 등)에서는 X-Member-Id 가 없는 것으로 보인다.
 */
public class JwtMemberIdHeaderFilter extends OncePerRequestFilter {

    static final String HEADER = "X-Member-Id";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        chain.doFilter(new MemberIdRequest(request, memberIdFromToken()), response);
    }

    /** 토큰 검사를 통과했으면 subject(회원 UUID), 아니면 null */
    private static String memberIdFromToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
            return jwt.getSubject();
        }
        return null;
    }

    /** X-Member-Id 만 토큰 값으로 바꿔 보이게 하는 요청 */
    private static final class MemberIdRequest extends HttpServletRequestWrapper {

        private final String memberId;

        MemberIdRequest(HttpServletRequest request, String memberId) {
            super(request);
            this.memberId = memberId;
        }

        @Override
        public String getHeader(String name) {
            return HEADER.equalsIgnoreCase(name) ? memberId : super.getHeader(name);
        }

        @Override
        public Enumeration<String> getHeaders(String name) {
            if (HEADER.equalsIgnoreCase(name)) {
                return memberId == null ? Collections.emptyEnumeration() : Collections.enumeration(Set.of(memberId));
            }
            return super.getHeaders(name);
        }

        @Override
        public Enumeration<String> getHeaderNames() {
            Set<String> names = new LinkedHashSet<>();
            for (Enumeration<String> e = super.getHeaderNames(); e.hasMoreElements(); ) {
                String name = e.nextElement();
                if (!HEADER.equalsIgnoreCase(name)) names.add(name);
            }
            if (memberId != null) names.add(HEADER);
            return Collections.enumeration(names);
        }
    }
}
