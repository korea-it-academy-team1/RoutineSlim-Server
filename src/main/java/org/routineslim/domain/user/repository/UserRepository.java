package org.routineslim.domain.user.repository;

import org.routineslim.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    // 아이디 중복 확인
    boolean existsByMemberName(String memberName);

    // 로그인 - 아이디로 회원 조회
    Optional<User> findByMemberName(String memberName);

    // 이메일 중복 여부 확인
    boolean existsByEmail(String email);

    // [회원가입 필수값 - 권기쁨] 전화번호당 1계정 (하이픈 없는 숫자로 저장·비교)
    boolean existsByPhone(String phone);

    // 탈퇴하지 않은 회원 조회
    Optional<User> findByMemberIdAndDeletedAtIsNull(UUID memberId);
}
