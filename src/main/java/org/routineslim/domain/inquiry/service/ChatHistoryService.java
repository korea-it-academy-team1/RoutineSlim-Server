package org.routineslim.domain.inquiry.service;

import org.routineslim.domain.inquiry.dto.ChatHistoryDTO;
import org.springframework.data.domain.Page;

import java.util.UUID;

public interface ChatHistoryService {

    // 로그인 회원의 채팅 기록 저장
    void saveMemberChat(UUID memberId, String question, String answer);

    // 로그인 회원의 채팅 기록을 페이지 단위로 조회
    Page<ChatHistoryDTO> getMemberHistory(UUID memberId, int page);
}
