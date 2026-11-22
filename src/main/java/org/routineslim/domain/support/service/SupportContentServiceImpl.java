package org.routineslim.domain.support.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.routineslim.domain.support.dto.SupportContentDTO;
import org.routineslim.domain.support.dto.SupportContentRequestDTO;
import org.routineslim.domain.support.entity.ContentKind;
import org.routineslim.domain.support.entity.SupportContent;
import org.routineslim.domain.support.repository.SupportContentRepository;
import org.routineslim.domain.user.service.AdminChecker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
@Service
@Slf4j
@Transactional
public class SupportContentServiceImpl implements SupportContentService {

    private static final int MAX_TITLE_LENGTH = 200;
    private static final int MAX_CATEGORY_LENGTH = 30;
    private static final int MAX_CONTENT_LENGTH = 10_000;

    private final SupportContentRepository supportContentRepository;
    private final AdminChecker adminChecker;
    private final Clock clock;

    // 공개된 목록
    @Override
    @Transactional(readOnly = true)
    public List<SupportContentDTO> getPublishedContents(ContentKind kind) {
        return supportContentRepository.findByKindAndPublishedTrueOrderByCreatedAtDescContentIdDesc(kind).stream()
                .map(this::toDTO)
                .toList();
    }

    // 공개된 1건
    @Override
    @Transactional(readOnly = true)
    public SupportContentDTO getPublishedContent(ContentKind kind, Long contentId) {
        return supportContentRepository.findByContentIdAndKindAndPublishedTrue(contentId, kind)
                .map(this::toDTO)
                .orElseThrow(() -> new IllegalArgumentException(label(kind) + "을(를) 찾을 수 없습니다."));
    }

    // 관리자: 비공개 포함 목록
    @Override
    @Transactional(readOnly = true)
    public List<SupportContentDTO> getContentsForAdmin(UUID memberId, ContentKind kind) {
        adminChecker.requireAdmin(memberId);
        return supportContentRepository.findByKindOrderByCreatedAtDescContentIdDesc(kind).stream()
                .map(this::toDTO)
                .toList();
    }

    // 관리자: 1건 (비공개 포함)
    @Override
    @Transactional(readOnly = true)
    public SupportContentDTO getContentForAdmin(UUID memberId, ContentKind kind, Long contentId) {
        adminChecker.requireAdmin(memberId);
        return toDTO(findContent(kind, contentId));
    }

    // 관리자: 작성
    @Override
    public SupportContentDTO createContent(UUID memberId, ContentKind kind, SupportContentRequestDTO request) {
        adminChecker.requireAdmin(memberId);

        LocalDateTime now = LocalDateTime.now(clock).withNano(0);
        SupportContent content = SupportContent.builder()
                .kind(kind)
                .memberId(memberId)
                .createdAt(now)
                .updatedAt(now)
                .build();
        apply(content, request);

        return toDTO(supportContentRepository.save(content));
    }

    // 관리자: 수정
    @Override
    public SupportContentDTO updateContent(UUID memberId, ContentKind kind, Long contentId,
                                           SupportContentRequestDTO request) {
        adminChecker.requireAdmin(memberId);

        SupportContent content = findContent(kind, contentId);
        apply(content, request);
        content.setUpdatedAt(LocalDateTime.now(clock).withNano(0));

        return toDTO(supportContentRepository.save(content));
    }

    // 관리자: 삭제
    @Override
    public void deleteContent(UUID memberId, ContentKind kind, Long contentId) {
        adminChecker.requireAdmin(memberId);
        supportContentRepository.delete(findContent(kind, contentId));
    }

    // ------------------------------------------------------------------------

    private SupportContent findContent(ContentKind kind, Long contentId) {
        return supportContentRepository.findById(contentId)
                .filter(content -> content.getKind() == kind)
                .orElseThrow(() -> new IllegalArgumentException(label(kind) + "을(를) 찾을 수 없습니다."));
    }

    // 요청 값 확인 후 반영 (공개 여부는 빼면 공개)
    private void apply(SupportContent content, SupportContentRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("요청 내용이 없습니다.");
        }
        content.setTitle(requireText(request.getTitle(), "제목", MAX_TITLE_LENGTH));
        content.setCategory(requireText(request.getCategory(), "분류", MAX_CATEGORY_LENGTH));
        content.setContent(requireText(request.getContent(), "내용", MAX_CONTENT_LENGTH));
        content.setPublished(request.getPublished() == null || request.getPublished());
    }

    // 필수 문자열 확인 (앞뒤 공백 제거)
    private String requireText(String value, String name, int maxLength) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException(name + "을(를) 입력해 주세요.");
        }
        if (text.length() > maxLength) {
            throw new IllegalArgumentException(name + "은(는) " + maxLength + "자 이하여야 합니다.");
        }
        return text;
    }

    private String label(ContentKind kind) {
        return kind == ContentKind.NOTICE ? "공지사항" : "FAQ";
    }

    // 엔티티 → DTO
    private SupportContentDTO toDTO(SupportContent content) {
        return SupportContentDTO.builder()
                .id(content.getContentId())
                .category(content.getCategory())
                .title(content.getTitle())
                .content(content.getContent())
                .published(Boolean.TRUE.equals(content.getPublished()))
                .createdAt(content.getCreatedAt())
                .updatedAt(content.getUpdatedAt() != null ? content.getUpdatedAt() : content.getCreatedAt())
                .build();
    }
}
