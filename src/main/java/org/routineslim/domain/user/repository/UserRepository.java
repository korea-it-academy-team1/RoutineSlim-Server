package org.routineslim.domain.user.repository;

import jakarta.persistence.LockModeType;
import org.routineslim.domain.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    // 아이디 중복 확인
    boolean existsByMemberName(String memberName);

    // 로그인 - 아이디로 회원 조회
    Optional<User> findByMemberName(String memberName);

    // 비밀번호 찾기 - 탈퇴하지 않은 회원을 아이디로 조회
    Optional<User> findByMemberNameAndDeletedAtIsNull(String memberName);

    // 이메일 중복 여부 확인
    boolean existsByEmail(String email);

    // [회원가입 필수값 - 권기쁨] 전화번호당 1계정 (하이픈 없는 숫자로 저장·비교)
    boolean existsByPhone(String phone);

    // 탈퇴하지 않은 회원 조회
    Optional<User> findByMemberIdAndDeletedAtIsNull(UUID memberId);

    // 아이디 찾기 - 이름과 이메일로 회원 조회
    Optional<User> findByNameAndEmailAndDeletedAtIsNull(String name, String email);

    // 비밀번호 재설정 - 아이디와 이메일로 회원 조회 및 쓰기 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findByMemberNameAndEmailAndDeletedAtIsNull(String memberName, String email);

    // 회원 UUID로 회원 조회 및 쓰기 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findForUpdateByMemberIdAndDeletedAtIsNull(UUID memberId);

    // 이메일로 회원 조회 및 쓰기 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findForUpdateByEmailAndDeletedAtIsNull(String email);
}
