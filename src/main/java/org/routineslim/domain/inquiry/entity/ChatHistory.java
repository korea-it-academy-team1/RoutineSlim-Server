package org.routineslim.domain.inquiry.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "chat_history",
        indexes = {
                @Index(
                        // 회원별 채팅 내역 조회용 인덱스
                        name = "idx_chat_history_member_created",
                        columnList = "member_id, created_at"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatHistory {

    // 채팅 기록 고유번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "chat_id")
    private Long chatId;

    // 질문한 회원 UUID
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "member_id", nullable = false, columnDefinition = "BINARY(16)")
    private UUID memberId;

    // 사용자가 입력한 질문
    @Column(name = "question", nullable = false, columnDefinition = "TEXT")
    private String question;

    // AI가 생성한 답변
    @Column(name = "answer", nullable = false, columnDefinition = "TEXT")
    private String answer;

    // 채팅 기록 생성 시간
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
