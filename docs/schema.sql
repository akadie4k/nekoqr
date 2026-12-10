-- =========================================================
-- NekoQR database schema (MySQL 8.0 or later)
-- Run: mysql -u root -p < docs/schema.sql
-- The app uses ddl-auto=validate, so these tables must exist before it starts.
-- =========================================================

CREATE DATABASE IF NOT EXISTS nekoqr
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE nekoqr;

-- ---------------------------------------------------------
-- users: accounts for login
-- id is a UUID stored as BINARY(16) (what Hibernate uses for java.util.UUID).
--   Read it with: SELECT BIN_TO_UUID(id) AS id, username FROM users;
-- password_hash holds a BCrypt hash, never the plain password.
-- ---------------------------------------------------------
CREATE TABLE users (
  id             BINARY(16)   NOT NULL,
  username       VARCHAR(50)  NOT NULL,
  password_hash  VARCHAR(100) NOT NULL,
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_users_username UNIQUE (username)
) ENGINE=InnoDB;

-- ---------------------------------------------------------
-- short_links: one row per short link
-- user_id is nullable: links can be created without an account.
-- short_code uses utf8mb4_bin so it is case-sensitive ("aB3" and "ab3" differ),
--   needed because codes are generated from Base62 (upper and lower case).
-- ---------------------------------------------------------
CREATE TABLE short_links (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  user_id       BINARY(16)    DEFAULT NULL,
  short_code    VARCHAR(16)   CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL,
  original_url  VARCHAR(2048) NOT NULL,
  click_count   BIGINT        NOT NULL DEFAULT 0,
  is_active     BOOLEAN       NOT NULL DEFAULT TRUE,
  expires_at    DATETIME      NULL,
  created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uk_short_links_short_code UNIQUE (short_code),
  -- "My links" page: one user's links, newest first
  KEY idx_short_links_user (user_id, id),
  -- Deleting a user keeps their links, without an owner
  CONSTRAINT fk_short_links_user FOREIGN KEY (user_id)
    REFERENCES users (id) ON DELETE SET NULL
) ENGINE=InnoDB;
