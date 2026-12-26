package org.routineslim.domain.inquiry.service;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.routineslim.domain.inquiry.entity.ChatHistory;
import org.routineslim.domain.inquiry.repository.ChatHistoryRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ChatHistoryServiceImplTest {

    // 서버 시간대가 UTC 여도 채팅 시각은 한국 시간으로 저장한다
    @Test
    void savesKoreanTime() {
        ChatHistoryRepository repository = mock(ChatHistoryRepository.class);
        Clock clock = Clock.fixed(Instant.parse("2026-12-26T02:58:00Z"), ZoneId.of("Asia/Seoul"));

        new ChatHistoryServiceImpl(repository, clock)
                .saveMemberChat(UUID.randomUUID(), "질문", "답변");

        ArgumentCaptor<ChatHistory> saved = ArgumentCaptor.forClass(ChatHistory.class);
        verify(repository).save(saved.capture());
        assertEquals(LocalDateTime.of(2026, 12, 26, 11, 58), saved.getValue().getCreatedAt());
    }
}
