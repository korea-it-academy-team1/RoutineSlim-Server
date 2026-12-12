package org.routineslim.domain.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.routineslim.domain.auth.dto.FindIdDTO;
import org.routineslim.domain.auth.dto.PasswordResetDTO;
import org.routineslim.domain.auth.entity.PasswordReset;
import org.routineslim.domain.auth.exception.InvalidVerificationCodeException;
import org.routineslim.domain.auth.repository.PasswordResetRepository;
import org.routineslim.domain.auth.repository.SocialAccountRepository;
import org.routineslim.domain.user.entity.User;
import org.routineslim.domain.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
@Transactional
public class AccountRecoveryServiceImpl implements AccountRecoveryService {

    private final UserRepository userRepository;
    private final PasswordResetRepository passwordResetRepository;
    private final PasswordEncoder passwordEncoder;
    private final SocialAccountRepository socialAccountRepository;
    private final EmailService emailService;

    // 인증번호 생성용 객체 (SecureRandom은 보안에 적합한 난수를 생성하는 클래스)
    private static final SecureRandom secureRandom = new SecureRandom();

    // 인증번호 해시 처리용 비밀키
    @Value("${password-reset.secret}")
    private String resetSecret;

    // 인증번호 해시 처리
    private String hashCode(String code) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");

            SecretKeySpec secretKey = new SecretKeySpec(
                    resetSecret.getBytes(StandardCharsets.UTF_8),
                    "HmacSHA256"
            );

            mac.init(secretKey);

            byte[] hash = mac.doFinal(
                    code.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (Exception e) {
            throw new IllegalStateException("인증번호 해시 처리 실패", e);
        }
    }


    // 아이디 찾기
    @Override
    public String findMemberName(FindIdDTO dto) {

        // 이메일 발송 설정 여부 확인
        emailService.validateConfiguration();

        // 이름 입력 확인
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("이름을 입력해 주세요.");
        }

        // 이메일 입력 확인
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("이메일을 입력해 주세요.");
        }

        // 이름과 이메일 앞뒤 공백 제거
        String name = dto.getName().trim();
        String email = dto.getEmail().trim();

        // 이름과 이메일로 회원 조회
        User user = userRepository
                .findByNameAndEmailAndDeletedAtIsNull(name, email)
                .orElse(null);

        // 일치하는 회원이 없는 경우
        if (user == null) {
            return "";
        }

        // 소셜 로그인 회원이면 종료
        if (socialAccountRepository.existsByMember(user)) {
            return "";
        }

        // 등록된 이메일로 아이디 발송
        emailService.sendMemberName(
                user.getEmail(),
                user.getMemberName()
        );

        // 회원 아이디 가져오기
        String memberName = user.getMemberName();

        // 아이디가 3자리 이하인 경우 전체 가리기
        if (memberName.length() <= 3) {
            return "*".repeat(memberName.length());
        }

        // 아이디 앞 3자리만 표시하고 나머지는 가리기
        return memberName.substring(0, 3)
                + "*".repeat(memberName.length() - 3);
    }

    // 비밀번호 재설정 인증번호 발송
    @Override
    public void sendCode(PasswordResetDTO dto) {

        // 인증번호 해시 처리용 비밀키 설정 여부 확인
        if (resetSecret == null || resetSecret.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "비밀번호 재설정 서비스가 설정되지 않았습니다."
            );
        }

        // 이메일 발송 설정 여부 확인
        emailService.validateConfiguration();

        // 아이디 입력 여부 확인
        if (dto.getMemberName() == null || dto.getMemberName().isBlank()) {
            throw new IllegalArgumentException("아이디를 입력해 주세요.");
        }

        // 이메일 입력 여부 확인
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("이메일을 입력해 주세요.");
        }

        // 아이디와 이메일 앞뒤 공백 제거
        String memberName = dto.getMemberName().trim();
        String email = dto.getEmail().trim();

        // 아이디로 탈퇴하지 않은 회원 조회
        userRepository.findByMemberNameAndDeletedAtIsNull(memberName)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "존재하지 않는 아이디입니다."
                ));

        // 아이디와 이메일 일치 여부 확인 및 쓰기 잠금
        User user = userRepository
                .findByMemberNameAndEmailAndDeletedAtIsNull(memberName, email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "등록된 이메일과 일치하지 않습니다."
                ));

        // 소셜 로그인 회원 여부 확인
        if (socialAccountRepository.existsByMember(user)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "소셜 로그인 회원은 비밀번호를 재설정할 수 없습니다."
            );
        }

        // 현재 시간
        LocalDateTime now = LocalDateTime.now();

        // 해당 회원의 가장 최근 인증번호 요청 조회
        PasswordReset lastReset = passwordResetRepository
                .findFirstByMemberIdOrderByResetIdDesc(user.getMemberId())
                .orElse(null);

        // 인증번호 재발송 제한 (60초)
        if (lastReset != null &&
                now.isBefore(lastReset.getCreatedAt().plusSeconds(60))) {
            return;
        }

        // 6자리 인증번호 생성
        String code = String.format("%06d", secureRandom.nextInt(1000000));

        // 인증번호 만료 시간 설정 (5분)
        LocalDateTime expiresAt = now.plusMinutes(5);

        // 인증번호 해시 처리
        String codeHash = hashCode(code);

        // 비밀번호 재설정 객체 생성 (하나의 Entity 객체에 담는 과정)
        PasswordReset passwordReset = PasswordReset.builder()
                .memberId(user.getMemberId())
                .email(user.getEmail())
                .codeHash(codeHash)
                .expiresAt(expiresAt)
                .attemptCount(0)
                .build();

        // 인증정보 DB 저장
        passwordResetRepository.save(passwordReset);

        // 이메일 제목
        String subject = "RoutineSlim 비밀번호 재설정 인증번호";

        // 이메일 내용
        String body = "인증번호는 " + code + "입니다.\n"
                + "인증번호의 유효시간은 5분입니다.";

        // 인증번호 이메일 발송
        emailService.sendEmail(user.getEmail(), subject, body);

    }

    // 인증번호 확인 및 재설정 토큰 반환
    @Override
    // 인증번호가 틀렸을 때 증가한 실패 횟수를 DB에 남기기 위해 사용
    @Transactional(noRollbackFor = InvalidVerificationCodeException.class)
    public String verifyCode(PasswordResetDTO dto) {

        // 인증번호 해시 처리용 비밀키 설정 여부 확인
        if (resetSecret == null || resetSecret.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "비밀번호 재설정 서비스가 설정되지 않았습니다."
            );
        }

        // 이메일 입력 여부 확인
        if (dto.getEmail() == null || dto.getEmail().isBlank()) {
            throw new IllegalArgumentException("이메일을 입력해 주세요.");
        }

        // 인증번호 입력 여부 확인
        if (dto.getCode() == null || dto.getCode().isBlank()) {
            throw new IllegalArgumentException("인증번호를 입력해 주세요.");
        }

        // 이메일과 인증번호 앞뒤 공백 제거
        String email = dto.getEmail().trim();
        String code = dto.getCode().trim();

        // 인증번호가 숫자 6자리인지 확인
        if (!code.matches("[0-9]{6}")) {
            throw new IllegalArgumentException("인증번호는 숫자 6자리로 입력해 주세요.");
        }

        // 이메일로 회원 조회 및 쓰기 잠금
        User user = userRepository
                .findForUpdateByEmailAndDeletedAtIsNull(email)
                .orElseThrow(() -> new IllegalArgumentException(
                        "유효한 인증정보가 없습니다."
                ));

        // 소셜 로그인 회원 여부 확인
        if (socialAccountRepository.existsByMember(user)) {
            throw new IllegalArgumentException("유효한 인증정보가 없습니다.");
        }

        // 해당 회원의 가장 최근 인증번호 요청 조회
        PasswordReset passwordReset = passwordResetRepository
                .findFirstByMemberIdOrderByResetIdDesc(user.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "유효한 인증정보가 없습니다."
                ));

        // 인증번호 발급 이후 이메일 변경 여부 확인
        if (!user.getEmail().equals(passwordReset.getEmail())) {
            throw new IllegalArgumentException(
                    "회원 이메일이 변경되었습니다. 다시 인증해 주세요."
            );
        }

        // 현재 시간
        LocalDateTime now = LocalDateTime.now();

        // 인증번호 만료시간 확인
        if (!now.isBefore(passwordReset.getExpiresAt())) {
            throw new IllegalArgumentException("인증번호가 만료되었습니다.");
        }

        // 이미 인증된 요청인지 확인
        if (passwordReset.getVerifiedAt() != null) {
            throw new IllegalArgumentException("이미 인증된 인증번호입니다.");
        }

        // 이미 사용된 요청인지 확인
        if (passwordReset.getUsedAt() != null) {
            throw new IllegalArgumentException("이미 사용된 인증번호입니다.");
        }

        // 인증 실패 횟수 확인 (최대 5회)
        if (passwordReset.getAttemptCount() >= 5) {
            throw new IllegalArgumentException(
                    "인증 횟수를 초과했습니다. 인증번호를 다시 발급받아 주세요."
            );
        }

        // 사용자가 입력한 인증번호 해시 처리
        String inputCodeHash = hashCode(code);

        // DB에 저장된 인증번호 해시값과 비교
        if (!MessageDigest.isEqual(
                inputCodeHash.getBytes(StandardCharsets.UTF_8),
                passwordReset.getCodeHash().getBytes(StandardCharsets.UTF_8))) {

            // 인증 실패 횟수 증가
            passwordReset.setAttemptCount(
                    passwordReset.getAttemptCount() + 1
            );

            // 인증 실패 횟수 저장
            passwordResetRepository.save(passwordReset);

            // 인증번호 불일치 예외 발생
            throw new InvalidVerificationCodeException("인증번호가 일치하지 않습니다.");
        }

        // 비밀번호 재설정용 토큰 생성
        byte[] tokenBytes = new byte[32];
        secureRandom.nextBytes(tokenBytes);

        String resetToken = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(tokenBytes);

        // 비밀번호 재설정용 토큰 해시 처리
        String resetTokenHash = hashCode(resetToken);

        // 비밀번호 재설정 토큰 만료시간 설정 (5분)
        LocalDateTime tokenExpiresAt = LocalDateTime.now().plusMinutes(5);

        // 인증 성공 시간 설정
        passwordReset.setVerifiedAt(LocalDateTime.now());

        // 비밀번호 재설정 토큰 해시값 설정
        passwordReset.setResetTokenHash(resetTokenHash);

        // 비밀번호 재설정 토큰 만료시간 설정
        passwordReset.setTokenExpiresAt(tokenExpiresAt);

        // 인증정보 DB 저장
        passwordResetRepository.save(passwordReset);

        // 비밀번호 재설정용 토큰 반환
        return resetToken;
    }

    // 비밀번호 재설정
    @Override
    public void resetPassword(PasswordResetDTO dto) {

        // 인증번호 및 재설정 토큰 해시 처리용 비밀키 설정 여부 확인
        if (resetSecret == null || resetSecret.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "비밀번호 재설정 서비스가 설정되지 않았습니다."
            );
        }

        // 비밀번호 재설정 토큰 입력 여부 확인
        if (dto.getResetToken() == null || dto.getResetToken().isBlank()) {
            throw new IllegalArgumentException("비밀번호 재설정 토큰이 없습니다.");
        }

        // 새로운 비밀번호 입력 여부 확인
        if (dto.getNewPassword() == null || dto.getNewPassword().isBlank()) {
            throw new IllegalArgumentException("새로운 비밀번호를 입력해 주세요.");
        }

        // 비밀번호 재설정 토큰 가져오기
        String resetToken = dto.getResetToken();

        // 비밀번호 재설정 토큰 해시 처리
        String resetTokenHash = hashCode(resetToken);

        // 재설정 토큰에 해당하는 회원 UUID 조회
        UUID memberId = passwordResetRepository
                .findMemberIdByResetTokenHash(resetTokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "유효하지 않은 비밀번호 재설정 토큰입니다."
                ))
                .getMemberId();

        // 회원 정보 조회 및 쓰기 잠금 (탈퇴 회원 제외)
        User user = userRepository
                .findForUpdateByMemberIdAndDeletedAtIsNull(memberId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "유효한 회원정보가 없습니다."
                ));

        // 비밀번호 재설정 토큰 해시값으로 인증정보 조회 및 쓰기 잠금
        PasswordReset passwordReset = passwordResetRepository
                .findByResetTokenHash(resetTokenHash)
                .orElseThrow(() -> new IllegalArgumentException(
                        "유효하지 않은 비밀번호 재설정 토큰입니다."
                ));

        // 현재 시간
        LocalDateTime now = LocalDateTime.now();

        // 비밀번호 재설정 토큰 만료시간 확인
        if (passwordReset.getTokenExpiresAt() == null ||
                !now.isBefore(passwordReset.getTokenExpiresAt())) {
            throw new IllegalArgumentException(
                    "비밀번호 재설정 시간이 만료되었습니다. 다시 인증해 주세요."
            );
        }

        // 이메일 인증 완료 여부 확인
        if (passwordReset.getVerifiedAt() == null) {
            throw new IllegalArgumentException("이메일 인증이 완료되지 않았습니다.");
        }

        // 이미 사용된 재설정 토큰인지 확인
        if (passwordReset.getUsedAt() != null) {
            throw new IllegalArgumentException("이미 사용된 비밀번호 재설정 토큰입니다.");
        }

        // 해당 회원의 가장 최근 인증 요청 조회
        PasswordReset lastReset = passwordResetRepository
                .findFirstByMemberIdOrderByResetIdDesc(passwordReset.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "유효한 인증정보가 없습니다."
                ));

        // 가장 최근 인증 요청인지 확인
        if (!passwordReset.getResetId().equals(lastReset.getResetId())) {
            throw new IllegalArgumentException(
                    "이전에 발급된 재설정 토큰입니다. 다시 인증해 주세요."
            );
        }

        // 인증 이후 회원 이메일 변경 여부 확인
        if (user.getEmail() == null ||
                !user.getEmail().equals(passwordReset.getEmail())) {
            throw new IllegalArgumentException(
                    "회원 이메일이 변경되었습니다. 다시 인증해 주세요."
            );
        }

        // 소셜 로그인 회원 여부 확인
        if (socialAccountRepository.existsByMember(user)) {
            throw new IllegalArgumentException(
                    "소셜 로그인 회원은 비밀번호를 재설정할 수 없습니다."
            );
        }

        // 새로운 비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(dto.getNewPassword());

        // 회원 비밀번호 변경
        user.setMemberPassword(encodedPassword);

        // 변경된 회원정보 DB 저장
        userRepository.save(user);

        // 비밀번호 재설정 토큰 사용 완료 시간 설정
        passwordReset.setUsedAt(LocalDateTime.now());

        // 변경된 인증정보 DB 저장
        passwordResetRepository.save(passwordReset);
    }
}
