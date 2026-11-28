package org.routineslim.domain.inquiry.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatRequestDTO {

    // 사용할 AI 모델 이름
    private String model;

    // Groq에 전달할 대화 메시지 목록
    private List<MessageDTO> messages;

    // AI 답변의 무작위성 조절
    private Double temperature;
}
