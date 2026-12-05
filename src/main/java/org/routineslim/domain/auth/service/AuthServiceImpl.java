package org.routineslim.domain.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.routineslim.domain.auth.dto.LoginRequestDTO;
import org.routineslim.domain.auth.dto.SignupRequestDTO;
import org.routineslim.domain.auth.repository.SocialAccountRepository;
import org.routineslim.domain.user.entity.User;
import org.routineslim.domain.user.repository.UserRepository;
import org.routineslim.global.util.UuidV7Generator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;
import java.util.regex.Pattern;

@RequiredArgsConstructor
@Service
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService{

    private final UserRepository userRepository;
    private final PasswordEncoder  passwordEncoder;
    private final SocialAccountRepository socialAccountRepository;

    // [회원가입 필수값 - 권기쁨] 앱 signupForm.ts 와 같은 규칙
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    // 하이픈을 빼고 숫자 10~11자리 (예: 010-1234-5678, 01012345678)
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(?=(?:\\D*\\d){10,11}\\D*$)[0-9-]+$");

    private static String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    // 회원가입
    @Override
    public UUID signup(SignupRequestDTO signupRequestDTO) {

        // [회원가입 필수값 - 권기쁨] 이메일·전화번호는 아이디·비밀번호 찾기에 쓰므로 필수
        String email = trimToNull(signupRequestDTO.getEmail());
        String phone = trimToNull(signupRequestDTO.getPhone());
        if (email == null || phone == null) {
            throw new IllegalArgumentException("이메일과 전화번호를 입력해 주세요.");
        }
        if (!EMAIL_PATTERN.matcher(email).matches() || email.length() > 255) {
            throw new IllegalArgumentException("이메일 형식을 확인해 주세요.");
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalArgumentException("전화번호는 숫자와 - 로 10~11자리를 입력해 주세요.");
        }
        // 010-1234-5678 과 01012345678 을 같은 번호로 보도록 숫자만 남긴다
        phone = phone.replace("-", "");

        // 아이디 중복 확인
        if (userRepository.existsByMemberName(signupRequestDTO.getMemberName())) {
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }

        // 이메일 중복 확인 (DB UNIQUE 라 그대로 저장하면 500 이 난다)
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("이미 가입된 이메일입니다.");
        }

        // 전화번호 중복 확인 (이메일·전화번호 모두 1계정)
        if (userRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("이미 가입된 전화번호입니다.");
        }

        // 비밀번호 해시처리
        String encodedPassword =
                passwordEncoder.encode(signupRequestDTO.getMemberPassword());

        // 회원 객체 생성 (DTO 데이터를 Member 엔티티로 변환)
        User member = User.builder()
                .memberId(UuidV7Generator.generate())
                .memberName(signupRequestDTO.getMemberName())
                .memberPassword(encodedPassword)
                .name(signupRequestDTO.getName())
                .email(email)
                .phone(phone)
                .build();

        // 회원 저장
        User saveUser = userRepository.save(member);

        // 5. 저장된 회원번호 반환
        return saveUser.getMemberId();
    }

    // 로그인
    @Override
    public UUID login(LoginRequestDTO loginRequestDTO) {

        // 아이디로 회원 조회
        User user = userRepository.findByMemberName(
                loginRequestDTO.getMemberName()
        ).orElseThrow(() ->
                new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다.")
        );

        // 탈퇴한 회원 로그인 차단
        if (user.getDeletedAt() != null) {
            throw new IllegalArgumentException(
                    "아이디 또는 비밀번호가 올바르지 않습니다."
            );
        }

        // 소셜 계정은 일반 로그인 사용 불가
        if (socialAccountRepository.existsByMember(user)) {
            throw new IllegalArgumentException("소셜 로그인으로 가입한 계정입니다. 소셜 로그인을 이용해 주세요.");
        }

        // 입력한 비밀번호 db에서 확인
        if (!passwordEncoder.matches(
                loginRequestDTO.getMemberPassword(),
                user.getMemberPassword()
        )) {
            throw new IllegalArgumentException("아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        // 회원번호 반환
        return user.getMemberId();
    }
}
