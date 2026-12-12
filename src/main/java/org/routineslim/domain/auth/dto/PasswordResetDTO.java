package org.routineslim.domain.auth.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PasswordResetDTO {

    // 회원 이름
    private String name;

    // 회원 아이디
    private String memberName;

    // 이메일
    private String email;

    // 이메일 인증번호
    private String code;

    // 비밀번호 재설정용 토큰
    private String resetToken;

    // 새로운 비밀번호
    private String newPassword;

    // 새로운 비밀번호 확인
    private String confirmPassword;
}
