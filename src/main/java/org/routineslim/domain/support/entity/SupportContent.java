package org.routineslim.domain.support.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "support_content")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportContent {

    // 콘텐츠 번호
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "content_id")
    private Long contentId;

    // 종류 (NOTICE, FAQ)
    @Enumerated(EnumType.STRING)
    @Column(name = "kind", nullable = false, length = 10)
    private ContentKind kind;

    // 분류
    @Column(name = "category", nullable = false, length = 30)
    private String category;

    // 제목
    @Column(name = "title", nullable = false, length = 200)
    private String title;

    // 내용
    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    // 공개 여부
    @Column(name = "published", nullable = false, columnDefinition = "tinyint(1)")
    private Boolean published;

    // 작성한 관리자
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "member_id", columnDefinition = "binary(16)", nullable = false, updatable = false)
    private UUID memberId;

    // 작성일 (저장 직후 응답에도 쓰도록 서비스에서 넣는다)
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 수정일 (서비스에서 넣는다)
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
