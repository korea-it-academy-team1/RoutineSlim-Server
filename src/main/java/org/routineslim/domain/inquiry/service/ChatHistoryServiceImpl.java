package org.routineslim.domain.inquiry.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.routineslim.domain.inquiry.dto.ChatHistoryDTO;
import org.routineslim.domain.inquiry.entity.ChatHistory;
import org.routineslim.domain.inquiry.repository.ChatHistoryRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
public class ChatHistoryServiceImpl implements ChatHistoryService{

    private final ChatHistoryRepository chatHistoryRepository;
    private final Clock clock; // 한국 시간 (TimeConfig)

    // 로그인 회원의 채팅 기록 저장
    @Override
    public void saveMemberChat(UUID memberId, String question, String answer) {

        ChatHistory chatHistory = ChatHistory.builder()
                .memberId(memberId)
                .question(question)
                .answer(answer)
                .createdAt(LocalDateTime.now(clock))
                .build();

        chatHistoryRepository.save(chatHistory);
    }

    // 로그인 회원의 채팅 기록을 페이지 단위로 조회
    @Override
    public Page<ChatHistoryDTO> getMemberHistory(UUID memberId, int page) {

        Pageable pageable = PageRequest.of(
                page,
                20,
                Sort.by(Sort.Direction.DESC, "createdAt", "chatId")
        );

        Page<ChatHistory> chatHistoryPage =
                chatHistoryRepository.findByMemberId(memberId, pageable);

        return chatHistoryPage.map(chatHistory ->
                ChatHistoryDTO.builder()
                        .chatId(chatHistory.getChatId())
                        .memberId(chatHistory.getMemberId())
                        .question(chatHistory.getQuestion())
                        .answer(chatHistory.getAnswer())
                        .createdAt(chatHistory.getCreatedAt())
                        .build()
        );
    }
}
