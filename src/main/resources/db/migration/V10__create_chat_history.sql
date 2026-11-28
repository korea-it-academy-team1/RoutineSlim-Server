-- 문의하기 AI 챗봇 대화 기록

CREATE TABLE chat_history (
    chat_id    BIGINT     NOT NULL AUTO_INCREMENT COMMENT '채팅 기록 번호',
    member_id  BINARY(16) NOT NULL COMMENT '회원 식별자 (UUIDv7)',
    question   TEXT       NOT NULL COMMENT '사용자가 입력한 질문',
    answer     TEXT       NOT NULL COMMENT 'AI 챗봇 답변',
    created_at DATETIME   NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '채팅 기록 생성일',

    -- 기본키
    CONSTRAINT pk_chat_history PRIMARY KEY (chat_id),

    -- 회원 테이블 외래키
    CONSTRAINT fk_chat_history_member
        FOREIGN KEY (member_id) REFERENCES member (member_id),

    -- 회원별 채팅 기록 조회용 인덱스
    INDEX idx_chat_history_member_created (member_id, created_at)

) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci
  COMMENT = '문의하기 AI 챗봇 대화 기록';