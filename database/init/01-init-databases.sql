-- Khởi tạo 3 database riêng biệt cho 3 Microservices (theo chuẩn LAB 2)

CREATE DATABASE IF NOT EXISTS library_user_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS library_book_db //library_catalog_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS library_borrow_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
