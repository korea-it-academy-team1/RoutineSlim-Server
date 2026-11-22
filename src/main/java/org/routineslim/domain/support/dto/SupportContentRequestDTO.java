package org.routineslim.domain.support.dto;

import lombok.*;

// 관리자 공지사항·FAQ 작성·수정 요청
// 예) {"title":"서비스 점검 안내","category":"점검","content":"...","published":true}
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportContentRequestDTO {

    // 제목 (200자 이하)
    private String title;

    // 분류 (30자 이하)
    private String category;

    // 내용 (10000자 이하)
    private String content;

    // 공개 여부 (빼면 공개)
    private Boolean published;
}
