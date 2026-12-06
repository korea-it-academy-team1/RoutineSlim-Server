package org.routineslim.domain.auth.service;

import org.routineslim.domain.auth.dto.FindIdDTO;
import org.routineslim.domain.auth.dto.PasswordResetDTO;

public interface AccountRecoveryService {

    // 아이디 찾기
    String findMemberName(FindIdDTO dto);

    // 비밀번호 재설정 인증번호 발송
    void sendCode(PasswordResetDTO dto);

    // 인증번호 확인 및 재설정 토큰 반환
    String verifyCode(PasswordResetDTO dto);

    // 비밀번호 재설정
    void resetPassword(PasswordResetDTO dto);
}
