package org.routineslim.domain.auth.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.routineslim.domain.auth.dto.*;
import org.routineslim.domain.auth.service.AccountRecoveryService;
import org.routineslim.domain.auth.service.AuthService;
import org.routineslim.domain.auth.service.SocialLoginService;
import org.routineslim.domain.auth.service.TokenService;
import org.routineslim.domain.subscription.service.PaymentCatchUpService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/*
 * [로그인 - 이대수] 3번 JWT 방식: 로그인·회원가입·소셜 로그인은 토큰(TokenResponseDTO)을 돌려준다.
 * 로그인이 필요한 다른 API 는 "Authorization: Bearer <accessToken>" 헤더로 부른다 (SecurityConfig).
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final SocialLoginService socialLoginService;

    // 아이디 찾기 및 비밀번호 재설정 서비스
    private final AccountRecoveryService accountRecoveryService;

    // 로그인 직후 밀린 청구 기록 채우기 (서버가 꺼져 있어 00:05 배치가 못 돈 날 대비, 회원마다 하루 한 번)
    private final PaymentCatchUpService paymentCatchUpService;

    // [JWT 로그인 - 이대수] 토큰 발급·재발급·폐기
    private final TokenService tokenService;

    // 회원가입
    // [JWT 로그인 - 권기쁨] 가입하면 바로 로그인된 상태로 토큰을 준다 (앱이 로그인 API 를 다시 부르지 않게)
    // 가입 화면에는 "로그인 상태 유지" 선택이 없으므로 유지(14일)로 발급한다
    @PostMapping("/signup")
    public TokenResponseDTO signup(@RequestBody SignupRequestDTO signupRequestDTO) {
        UUID memberId = authService.signup(signupRequestDTO);
        return tokenService.issue(memberId, true);
    }

    // [JWT 로그인 - 이대수] 아이디·비밀번호 확인은 기존 authService.login 이 하고,
    // 확인된 회원 식별자로 토큰을 발급해서 돌려준다 (응답: UUID → TokenResponseDTO)
    @PostMapping("/login")
    public TokenResponseDTO login(@RequestBody LoginRequestDTO loginRequestDTO) {
        UUID memberId = authService.login(loginRequestDTO);
        paymentCatchUpService.catchUpOncePerDay(memberId);
        return tokenService.issue(memberId, loginRequestDTO.isKeepLoggedIn());
    }

    // [JWT 로그인 - 이대수] 소셜 토큰 검증·회원 생성은 기존 socialLoginService 가 하고, 이어서 토큰을 발급한다
    // 소셜 로그인은 "로그인 상태 유지" 선택이 없으므로 유지(14일)로 발급한다
    @PostMapping("/social/login")
    public TokenResponseDTO socialLogin(@RequestBody SocialLoginRequestDTO socialLoginRequestDTO) {
        UUID memberId = socialLoginService.socialLogin(socialLoginRequestDTO);
        paymentCatchUpService.catchUpOncePerDay(memberId);
        return tokenService.issue(memberId, true);
    }

    // [JWT 로그인 - 이대수] 토큰 재발급
    // access token 이 만료돼서 401 을 받으면 앱/웹이 refresh token 으로 이 API 를 부른다
    // 응답의 refreshToken 은 새 값이므로 앱/웹은 저장된 값을 바꿔 둬야 한다 (예전 값은 폐기됨)
    @PostMapping("/refresh")
    public TokenResponseDTO refresh(@RequestBody RefreshTokenRequestDTO refreshTokenRequestDTO) {
        return tokenService.refresh(refreshTokenRequestDTO.getRefreshToken());
    }

    // [JWT 로그인 - 이대수] 로그아웃
    // 서버의 refresh token 을 폐기한다. 앱/웹은 저장해 둔 토큰 두 개를 지운다
    // (access token 은 서버에 저장하지 않으므로 만료 시각까지는 유효하다 → 수명을 짧게(30분) 둔 이유)
    @PostMapping("/logout")
    public void logout(@RequestBody RefreshTokenRequestDTO refreshTokenRequestDTO) {
        tokenService.logout(refreshTokenRequestDTO.getRefreshToken());
    }

    // 아이디 찾기
    @PostMapping(value = "/find-id", produces = "application/json")
    public String findMemberName(@RequestBody FindIdDTO dto) {

        // 아이디 찾기 및 이메일 발송
        String memberName = accountRecoveryService.findMemberName(dto);

        // 일부를 가린 아이디를 JSON 문자열로 반환
        return "\"" + memberName + "\"";
    }

    // 비밀번호 재설정 인증번호 발송
    @PostMapping("/password/send-code")
    public void sendCode(@RequestBody PasswordResetDTO dto) {
        accountRecoveryService.sendCode(dto);
    }

    // 인증번호 확인
    @PostMapping(value = "/password/verify-code", produces = "application/json")
    public String verifyCode(@RequestBody PasswordResetDTO dto) {
        String resetToken = accountRecoveryService.verifyCode(dto);
        return "\"" + resetToken + "\"";
    }

    // 비밀번호 재설정
    @PostMapping("/password/reset")
    public void resetPassword(@RequestBody PasswordResetDTO dto) {
        accountRecoveryService.resetPassword(dto);
    }
}
