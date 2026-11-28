package org.routineslim.domain.inquiry.repository;

import org.routineslim.domain.inquiry.entity.ChatHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {

    // 로그인 회원의 채팅 기록을 페이지 단위로 조회
    Page<ChatHistory> findByMemberId(UUID memberId, Pageable pageable);
}
