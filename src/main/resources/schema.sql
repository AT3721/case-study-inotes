-- ============================================
-- i-notes Database Schema
-- Chạy script này 1 lần để tạo database & bảng
-- Password trong file data mẫu là BCrypt hash của "123456"
-- ============================================

CREATE DATABASE IF NOT EXISTS iNotes
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE iNotes;

-- ============================================
-- 1. Bảng user
-- ============================================
CREATE TABLE IF NOT EXISTS user (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL
) ENGINE = InnoDB;

-- ============================================
-- 2. Bảng note_type (danh mục ghi chú)
-- ============================================
CREATE TABLE IF NOT EXISTS note_type (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    user_id     INT NOT NULL,
    CONSTRAINT fk_note_type_user
        FOREIGN KEY (user_id) REFERENCES user (id)
        ON DELETE CASCADE
) ENGINE = InnoDB;

-- ============================================
-- 3. Bảng note
-- ============================================
CREATE TABLE IF NOT EXISTS note (
    id      INT AUTO_INCREMENT PRIMARY KEY,
    title   VARCHAR(255) NOT NULL,
    content TEXT,
    type_id INT NULL,
    due_time DATETIME NULL,
    user_id INT NOT NULL,
    CONSTRAINT fk_note_user
        FOREIGN KEY (user_id) REFERENCES user (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_note_type
        FOREIGN KEY (type_id) REFERENCES note_type (id)
        ON DELETE SET NULL
) ENGINE = InnoDB;

-- ============================================
-- 4. Dữ liệu mẫu
--    user: admin / 123456
-- ============================================
INSERT INTO user (username, password)
VALUES ('admin', '$2a$10$W9GhLOWtci6ZZRmSEiWGp.hxNwGoq617/3.IMuckURcNSEcMKr84e');
