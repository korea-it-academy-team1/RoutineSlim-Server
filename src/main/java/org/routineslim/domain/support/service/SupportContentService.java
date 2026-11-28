package org.routineslim.domain.support.service;

import org.routineslim.domain.support.dto.SupportContentDTO;
import org.routineslim.domain.support.dto.SupportContentRequestDTO;
import org.routineslim.domain.support.entity.ContentKind;

import java.util.List;
import java.util.UUID;

public interface SupportContentService {

    // 공개된 공지사항·FAQ 목록 (최신순)
    List<SupportContentDTO> getPublishedContents(ContentKind kind);

    // 공개된 공지사항·FAQ 1건
    SupportContentDTO getPublishedContent(ContentKind kind, Long contentId);

    // 관리자: 비공개 포함 목록
    List<SupportContentDTO> getContentsForAdmin(UUID memberId, ContentKind kind);

    // 관리자: 1건 (비공개 포함)
    SupportContentDTO getContentForAdmin(UUID memberId, ContentKind kind, Long contentId);

    // 관리자: 작성
    SupportContentDTO createContent(UUID memberId, ContentKind kind, SupportContentRequestDTO request);

    // 관리자: 수정
    SupportContentDTO updateContent(UUID memberId, ContentKind kind, Long contentId, SupportContentRequestDTO request);

    // 관리자: 삭제
    void deleteContent(UUID memberId, ContentKind kind, Long contentId);
}
