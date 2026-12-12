package org.routineslim.domain.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@RequiredArgsConstructor
@Service
@Slf4j
public class EmailService {

    // 이메일 발송 객체
    private final JavaMailSender mailSender;

    // 발신자 이메일 주소
    @Value("${spring.mail.username:}")
    private String senderEmail;

    // 이메일 발송용 앱 비밀번호
    @Value("${spring.mail.password:}")
    private String mailPassword;

    // 이메일 발송 설정 여부 확인
    public void validateConfiguration() {

        if (senderEmail == null || senderEmail.isBlank()
                || mailPassword == null || mailPassword.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "이메일 서비스가 설정되지 않았습니다."
            );
        }
    }

    // 아이디 찾기 이메일 발송
    public void sendMemberName(String email, String memberName) {

        // 이메일 제목
        String subject = "[RoutineSlim] 아이디 찾기 안내";

        // 이메일 내용
        String body = "안녕하세요. RoutineSlim입니다.\n\n"
                + "회원님의 아이디는 " + memberName + " 입니다.\n\n"
                + "감사합니다.";

        // 이메일 발송
        sendEmail(email, subject, body);
    }

    // 이메일 발송
    public void sendEmail(String email, String subject, String body) {

        // 이메일 발송 설정 여부 확인
        validateConfiguration();

        // 이메일 메시지 객체 생성
        SimpleMailMessage message = new SimpleMailMessage();

        // 발신자 이메일 설정
        message.setFrom(senderEmail);

        // 수신자 이메일 설정
        message.setTo(email);

        // 이메일 제목 설정
        message.setSubject(subject);

        // 이메일 내용 설정
        message.setText(body);

        // 이메일 발송
        mailSender.send(message);

    }
}
