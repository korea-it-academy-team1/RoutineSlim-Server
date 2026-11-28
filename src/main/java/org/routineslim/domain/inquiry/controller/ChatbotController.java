package org.routineslim.domain.inquiry.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.routineslim.domain.inquiry.dto.ChatHistoryDTO;
import org.routineslim.domain.inquiry.dto.ChatRequestDTO;
import org.routineslim.domain.inquiry.dto.ChatResponseDTO;
import org.routineslim.domain.inquiry.service.ChatHistoryService;
import org.routineslim.domain.inquiry.service.ChatbotService;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequiredArgsConstructor
@Slf4j
@RestController
@RequestMapping("/inquiry")
public class ChatbotController {

    private final ChatHistoryService chatHistoryService;
    private final ChatbotService chatbotService;

    // 로그인 회원의 채팅 기록을 20개씩 조회
    @GetMapping("/history")
    public Page<ChatHistoryDTO> getMemberHistory(
            @RequestHeader("X-Member-Id") UUID memberId,
            @RequestParam(defaultValue = "0") int page) {

        return chatHistoryService.getMemberHistory(memberId, page);
    }

    // 로그인 회원의 질문을 AI에게 전달
    @PostMapping("/chat")
    public ChatResponseDTO ask(
            @RequestHeader("X-Member-Id") UUID memberId,
            @RequestBody ChatRequestDTO chatRequestDTO) {

        return chatbotService.ask(chatRequestDTO, memberId);
    }
}
