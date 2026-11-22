-- 회원 권한 (관리자 구분). 공지사항·FAQ 작성 같은 관리자 API 에서 쓴다
-- 기본값이 USER 라서 기존 회원은 모두 일반 회원이 되고, V3 의 admin 계정만 관리자로 바꾼다
ALTER TABLE member
    ADD COLUMN role VARCHAR(10) NOT NULL DEFAULT 'USER' COMMENT 'USER 일반 회원 / ADMIN 관리자' AFTER phone,
    ADD CONSTRAINT ck_member_role CHECK (role IN ('USER', 'ADMIN'));

UPDATE member SET role = 'ADMIN' WHERE member_id = X'019A3C2E000070008000000000000001';
