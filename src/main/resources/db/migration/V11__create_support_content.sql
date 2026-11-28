-- 공지사항·FAQ (앱: 마이 > 공지사항 / 웹: 고객센터, 관리자 > 콘텐츠 관리)
-- 공지와 FAQ 는 필드가 같아서 한 테이블에 두고 kind 로 구분한다. published = 0 이면 관리자 화면에서만 보인다
CREATE TABLE support_content (
    content_id BIGINT       NOT NULL AUTO_INCREMENT COMMENT '콘텐츠 번호',
    kind       VARCHAR(10)  NOT NULL COMMENT 'NOTICE 공지사항 / FAQ 자주 묻는 질문',
    category   VARCHAR(30)  NOT NULL COMMENT '분류 (예: 이용 안내, 업데이트, 점검)',
    title      VARCHAR(200) NOT NULL COMMENT '제목',
    content    TEXT         NOT NULL COMMENT '내용',
    published  TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '공개 여부',
    member_id  BINARY(16)   NOT NULL COMMENT '작성한 관리자',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '작성일',
    updated_at DATETIME     NULL     ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일',
    CONSTRAINT pk_support_content PRIMARY KEY (content_id),
    CONSTRAINT ck_support_content_kind CHECK (kind IN ('NOTICE', 'FAQ')),
    CONSTRAINT fk_support_content_member FOREIGN KEY (member_id) REFERENCES member (member_id),
    INDEX ix_support_content_list (kind, published, created_at)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '공지사항·FAQ';
