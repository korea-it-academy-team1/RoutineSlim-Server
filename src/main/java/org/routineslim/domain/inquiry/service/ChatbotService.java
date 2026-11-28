package org.routineslim.domain.inquiry.service;

import org.routineslim.domain.inquiry.dto.ChatRequestDTO;
import org.routineslim.domain.inquiry.dto.ChatResponseDTO;

import java.util.UUID;

public interface ChatbotService {

    // 로그인 회원의 질문을 AI에게 전달하고 답변 반환
    ChatResponseDTO ask(ChatRequestDTO chatRequestDTO, UUID memberId);

    
}
