package org.routineslim.domain.support.repository;

import org.routineslim.domain.support.entity.ContentKind;
import org.routineslim.domain.support.entity.SupportContent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SupportContentRepository extends JpaRepository<SupportContent, Long> {

    // 공개된 콘텐츠 (최신순)
    List<SupportContent> findByKindAndPublishedTrueOrderByCreatedAtDescContentIdDesc(ContentKind kind);

    // 공개된 콘텐츠 1건
    Optional<SupportContent> findByContentIdAndKindAndPublishedTrue(Long contentId, ContentKind kind);

    // 관리자: 비공개 포함 전체 (최신순)
    List<SupportContent> findByKindOrderByCreatedAtDescContentIdDesc(ContentKind kind);
}
