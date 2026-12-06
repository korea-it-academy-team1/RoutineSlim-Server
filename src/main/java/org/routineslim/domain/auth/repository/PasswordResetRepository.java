package org.routineslim.domain.auth.repository;

import jakarta.persistence.LockModeType;
import org.routineslim.domain.auth.entity.PasswordReset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetRepository extends JpaRepository<PasswordReset, Long> {

    // 이메일로 가장 최근 비밀번호 재설정 요청 조회
    Optional<PasswordReset> findFirstByEmailOrderByResetIdDesc(String email);

    // 비밀번호 재설정 토큰 해시값으로 조회 및 쓰기 잠금
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordReset> findByResetTokenHash(String resetTokenHash);

    // 회원별 가장 최근 비밀번호 재설정 요청 조회 (동시 요청 방지)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<PasswordReset> findFirstByMemberIdOrderByResetIdDesc(UUID memberId);

    // 재설정 토큰에 해당하는 회원 UUID 조회용 인터페이스
    interface MemberIdProjection {UUID getMemberId();}

    // 재설정 토큰 해시값으로 회원 UUID 조회
    Optional<MemberIdProjection> findMemberIdByResetTokenHash(String resetTokenHash);
}
