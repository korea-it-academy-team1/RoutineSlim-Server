package org.routineslim.domain.inquiry.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatHistoryDTO {

    // 대화번호
    private Long chatId;

    // 회원 식별자
    private UUID memberId;

    // 사용자 질문
    private String question;

    // AI 답변
    private String answer;

    // 질문시간
    private LocalDateTime createdAt;
}
