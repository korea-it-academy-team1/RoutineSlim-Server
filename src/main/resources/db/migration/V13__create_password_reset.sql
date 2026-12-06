CREATE TABLE password_reset (
    reset_id BIGINT NOT NULL AUTO_INCREMENT,
    member_id BINARY(16) NOT NULL,
    email VARCHAR(255) NOT NULL,
    code_hash VARCHAR(255) NOT NULL,
    expires_at DATETIME NOT NULL,
    attempt_count INT NOT NULL DEFAULT 0,
    reset_token_hash VARCHAR(255),
    token_expires_at DATETIME,
    verified_at DATETIME,
    used_at DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    PRIMARY KEY (reset_id),

    CONSTRAINT fk_password_reset_member
        FOREIGN KEY (member_id)
        REFERENCES member(member_id),

    INDEX idx_password_reset_member (member_id)
);