package org.routineslim.domain.support.dto;

import lombok.*;

import java.time.LocalDateTime;

// 공지사항·FAQ 1건 (웹 고객센터·관리자, 앱 마이 > 공지사항)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportContentDTO {

    // 콘텐츠 번호
    private Long id;

    // 분류 (예: 이용 안내)
    private String category;

    // 제목
    private String title;

    // 내용
    private String content;

    // 공개 여부 (일반 조회는 항상 true)
    private boolean published;

    // 작성일
    private LocalDateTime createdAt;

    // 수정일 (수정한 적 없으면 작성일)
    private LocalDateTime updatedAt;
}
