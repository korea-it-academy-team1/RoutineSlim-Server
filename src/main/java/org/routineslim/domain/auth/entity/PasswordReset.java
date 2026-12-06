package org.routineslim.domain.auth.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "password_reset")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordReset {

    // 비밀번호 재설정 요청 번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reset_id")
    private Long resetId;

    // 회원 번호
    @Column(name = "member_id", nullable = false,
            columnDefinition = "BINARY(16)")
    private UUID memberId;

    // 인증번호를 발송한 이메일
    @Column(name = "email", nullable = false, length = 255)
    private String email;

    // 인증번호 해시값
    @Column(name = "code_hash", nullable = false, length = 255)
    private String codeHash;

    // 인증번호 만료 시간
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    // 인증 실패 횟수
    @Builder.Default
    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount = 0;

    // 비밀번호 재설정 토큰 해시값
    @Column(name = "reset_token_hash", length = 255)
    private String resetTokenHash;

    // 재설정 토큰 만료 시간
    @Column(name = "token_expires_at")
    private LocalDateTime tokenExpiresAt;

    // 이메일 인증 완료 시간
    @Column(name = "verified_at")
    private LocalDateTime verifiedAt;

    // 비밀번호 재설정 완료 시간
    @Column(name = "used_at")
    private LocalDateTime usedAt;

    // 요청 생성 시간
    @Column(name = "created_at", nullable = false,
            insertable = false, updatable = false,
            columnDefinition = "DATETIME DEFAULT CURRENT_TIMESTAMP")
    private LocalDateTime createdAt;
}
