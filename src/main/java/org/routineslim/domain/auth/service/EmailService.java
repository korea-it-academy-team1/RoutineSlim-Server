package org.routineslim.domain.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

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

    // [메일 발송 - 권기쁨] Brevo 메일 API 키. 값이 있으면 Gmail SMTP 대신 Brevo 로 보낸다.
    // Render 무료 요금제는 메일 포트(25·465·587)를 막아서 SMTP 가 연결 시간 초과로 실패한다.
    // Brevo 는 일반 HTTPS(443)로 보내므로 막히지 않는다. 로컬은 키를 비워 두면 기존 Gmail SMTP 를 쓴다.
    @Value("${brevo.api-key:}")
    private String brevoApiKey;

    private final RestClient brevoClient = RestClient.builder()
            .baseUrl("https://api.brevo.com/v3")
            .build();

    private boolean useBrevo() {
        return brevoApiKey != null && !brevoApiKey.isBlank();
    }

    // 이메일 발송 설정 여부 확인
    public void validateConfiguration() {

        // 발신 주소는 공통으로 필요하고, 보내는 수단(Brevo 키 또는 Gmail 앱 비밀번호)이 하나는 있어야 한다
        boolean noSender = senderEmail == null || senderEmail.isBlank();
        boolean noSmtp = mailPassword == null || mailPassword.isBlank();

        if (noSender || (!useBrevo() && noSmtp)) {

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

        // Brevo 키가 있으면 HTTPS API 로 발송
        if (useBrevo()) {
            sendWithBrevo(email, subject, body);
            return;
        }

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

    // [메일 발송 - 권기쁨] Brevo 트랜잭션 메일 API 로 발송 (발신 주소는 Brevo 에서 인증한 주소여야 한다)
    private void sendWithBrevo(String email, String subject, String body) {

        Map<String, Object> request = Map.of(
                "sender", Map.of("name", "RoutineSlim", "email", senderEmail),
                "to", List.of(Map.of("email", email)),
                "subject", subject,
                "textContent", body
        );

        try {
            brevoClient.post()
                    .uri("/smtp/email")
                    .header("api-key", brevoApiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientException e) {
            log.error("Brevo 메일 발송 실패: {}", e.getMessage());
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "이메일 발송에 실패했습니다. 잠시 후 다시 시도해 주세요."
            );
        }
    }
}
