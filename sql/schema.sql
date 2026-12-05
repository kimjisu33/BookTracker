-- 데이터베이스 생성 및 선택
CREATE DATABASE IF NOT EXISTS booktracker DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE booktracker;

-- 1. API 도서 마스터 캐시 테이블
CREATE TABLE IF NOT EXISTS book_api_info (
    isbn VARCHAR(30) PRIMARY KEY COMMENT '도서 ISBN (고유키)',
    title VARCHAR(255) NOT NULL COMMENT '도서 제목',
    authors VARCHAR(255) COMMENT '저자 목록 (콤마 구분)',
    publisher VARCHAR(100) COMMENT '출판사',
    price INT DEFAULT 0 COMMENT '정가',
    sale_price INT DEFAULT 0 COMMENT '판매가(할인가)',
    thumbnail VARCHAR(500) COMMENT '표지 이미지 URL',
    contents TEXT COMMENT '책 소개 줄거리',
    cached_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'API 캐싱 일시'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. 내 서재 도서 관리 테이블
CREATE TABLE IF NOT EXISTS user_bookshelf (
    shelf_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '서재 고유 번호',
    isbn VARCHAR(30) NOT NULL COMMENT '도서 ISBN FK',
    status VARCHAR(20) NOT NULL DEFAULT 'BEFORE' COMMENT '독서 상태 (BEFORE: 읽기 전, READING: 독서 중, COMPLETED: 완독)',
    total_pages INT NOT NULL DEFAULT 300 COMMENT '총 페이지 수',
    current_page INT NOT NULL DEFAULT 0 COMMENT '현재 읽은 페이지 수',
    target_date DATE COMMENT '목표 완독일',
    rating INT DEFAULT 0 COMMENT '별점 (0~5)',
    review TEXT COMMENT '독후감',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '등록일',
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일',
    CONSTRAINT fk_bookshelf_isbn FOREIGN KEY (isbn) REFERENCES book_api_info(isbn) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 도서별 독서 노트 / 발췌 메모 테이블
CREATE TABLE IF NOT EXISTS reading_memo (
    memo_id INT AUTO_INCREMENT PRIMARY KEY COMMENT '메모 고유 번호',
    shelf_id INT NOT NULL COMMENT '서재 고유 번호 FK',
    page_num INT DEFAULT 0 COMMENT '인용 페이지',
    quote_text TEXT NOT NULL COMMENT '인상 깊은 구절',
    thought_text TEXT COMMENT '나의 단상',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '작성일',
    CONSTRAINT fk_memo_shelf FOREIGN KEY (shelf_id) REFERENCES user_bookshelf(shelf_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
