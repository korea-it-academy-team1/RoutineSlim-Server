package org.routineslim.domain.user.service;

import lombok.RequiredArgsConstructor;
import org.routineslim.domain.user.entity.MemberRole;
import org.routineslim.domain.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

// 관리자 확인 (member.role = ADMIN). 관리자 API 의 서비스 첫 줄에서 부른다
// [JWT 로그인 - 이대수] JWT 로 바꾸면 토큰 권한(ROLE_ADMIN) + SecurityConfig 로 옮길 수 있다
@Component
@RequiredArgsConstructor
public class AdminChecker {

    private final UserRepository userRepository;

    // 관리자인지 (탈퇴했거나 없는 회원은 false)
    public boolean isAdmin(UUID memberId) {
        return memberId != null && userRepository.findByMemberIdAndDeletedAtIsNull(memberId)
                .map(user -> user.getRole() == MemberRole.ADMIN)
                .orElse(false);
    }

    // 관리자가 아니면 403
    public void requireAdmin(UUID memberId) {
        if (!isAdmin(memberId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "관리자만 사용할 수 있습니다.");
        }
    }
}
