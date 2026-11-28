package org.routineslim.domain.inquiry.service;

import org.junit.jupiter.api.Test;
import org.routineslim.domain.inquiry.dto.ChatRequestDTO;
import org.routineslim.domain.inquiry.dto.MessageDTO;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChatbotServiceImplTest {

    // API 사용량 초과 오류
    @Test
    void testTooManyRequests() {

        // 가짜 채팅 기록 서비스 생성
        ChatHistoryService chatHistoryService =
                mock(ChatHistoryService.class);

        // Groq API의 429 오류 응답 생성
        WebClient webClient = WebClient.builder()
                .exchangeFunction(request ->
                        Mono.just(
                                ClientResponse.create(
                                        HttpStatus.TOO_MANY_REQUESTS
                                ).build()
                        )
                )
                .build();

        // 챗봇 서비스 생성
        ChatbotServiceImpl chatbotService =
                new ChatbotServiceImpl(
                        webClient,
                        chatHistoryService
                );

        // 테스트용 API 설정
        ReflectionTestUtils.setField(
                chatbotService, "apiKey", "test-key"
        );

        ReflectionTestUtils.setField(
                chatbotService, "apiUrl", "http://localhost/mock"
        );

        ReflectionTestUtils.setField(
                chatbotService, "model", "openai/gpt-oss-20b"
        );

        // 테스트용 사용자 질문 생성
        ChatRequestDTO request = new ChatRequestDTO(
                "openai/gpt-oss-20b",
                List.of(
                        new MessageDTO(
                                "user",
                                "구독은 어떻게 추가해?"
                        )
                ),
                0.2
        );

        UUID memberId = UUID.randomUUID();

        // 예외 발생 확인
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatbotService.ask(request, memberId)
        );

        // 429 상태 코드 확인
        assertEquals(
                HttpStatus.TOO_MANY_REQUESTS,
                exception.getStatusCode()
        );

        // 오류 메시지 확인
        assertEquals(
                "AI 사용량이 초과되었습니다. 잠시 후 다시 시도해 주세요.",
                exception.getReason()
        );

        // 채팅 기록이 저장되지 않았는지 확인
        verifyNoInteractions(chatHistoryService);
    }

    // Groq 서버 장애 오류
    @Test
    void testServerError() {

        // 가짜 채팅 기록 서비스 생성
        ChatHistoryService chatHistoryService =
                mock(ChatHistoryService.class);

        // Groq API의 500 오류 응답 생성
        WebClient webClient = WebClient.builder()
                .exchangeFunction(request ->
                        Mono.just(
                                ClientResponse.create(
                                        HttpStatus.INTERNAL_SERVER_ERROR
                                ).build()
                        )
                )
                .build();

        // 챗봇 서비스 생성
        ChatbotServiceImpl chatbotService =
                new ChatbotServiceImpl(
                        webClient,
                        chatHistoryService
                );

        // 테스트용 API 설정
        ReflectionTestUtils.setField(
                chatbotService, "apiKey", "test-key"
        );

        ReflectionTestUtils.setField(
                chatbotService, "apiUrl", "http://localhost/mock"
        );

        ReflectionTestUtils.setField(
                chatbotService, "model", "openai/gpt-oss-20b"
        );

        // 테스트용 사용자 질문 생성
        ChatRequestDTO request = new ChatRequestDTO(
                "openai/gpt-oss-20b",
                List.of(
                        new MessageDTO(
                                "user",
                                "구독은 어떻게 추가해?"
                        )
                ),
                0.2
        );

        UUID memberId = UUID.randomUUID();

        // 예외 발생 확인
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> chatbotService.ask(request, memberId)
        );

        // 503 상태 코드 확인
        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getStatusCode()
        );

        // 오류 메시지 확인
        assertEquals(
                "AI 서비스를 일시적으로 이용할 수 없습니다. 잠시 후 다시 시도해 주세요.",
                exception.getReason()
        );

        // 채팅 기록 서비스가 호출되지 않았는지 확인
        verifyNoInteractions(chatHistoryService);
    }
}