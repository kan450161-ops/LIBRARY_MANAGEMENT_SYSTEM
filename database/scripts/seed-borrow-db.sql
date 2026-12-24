-- Dữ liệu mẫu cho library_borrow_db (Borrow Service)

INSERT INTO borrow_records (id, user_id, handled_by, borrow_date, due_date, return_date, status, note, created_at, updated_at) VALUES
(1, 1, 2, '2026-12-01', '2026-12-15', '2026-12-14', 'RETURNED', 'Mượn giáo trình Java Spring Boot', NOW(), NOW()),
(2, 1, 2, '2026-12-10', '2026-12-24', NULL, 'BORROWED', 'Mượn sách Microservices', NOW(), NOW()),
(3, 2, 2, '2026-11-20', '2026-12-04', NULL, 'OVERDUE', 'Quá hạn trả sách cơ sở dữ liệu', NOW(), NOW()),
(4, 3, 2, '2026-12-05', '2026-12-19', '2026-12-18', 'RETURNED', 'Trả đúng hạn', NOW(), NOW()),
(5, 4, 2, '2026-12-12', '2026-12-26', NULL, 'BORROWED', 'Mượn sách ReactJS', NOW(), NOW()),
(6, 5, 2, '2026-12-01', '2026-12-15', '2026-12-17', 'RETURNED', 'Trả trễ 2 ngày', NOW(), NOW()),
(7, 3, 2, '2026-12-15', '2026-12-29', NULL, 'BORROWED', 'Mượn tài liệu Docker', NOW(), NOW()),
(8, 6, 2, '2026-11-25', '2026-12-09', NULL, 'OVERDUE', 'Chưa thấy trả sách', NOW(), NOW()),
(9, 7, 2, '2026-12-18', '2027-01-01', NULL, 'BORROWED', 'Mượn sách Clean Code', NOW(), NOW()),
(10, 8, 2, '2026-12-20', '2027-01-03', NULL, 'BORROWED', 'Mượn sách Design Patterns', NOW(), NOW())
ON DUPLICATE KEY UPDATE note = VALUES(note);

INSERT INTO borrow_items (id, borrow_record_id, book_id, book_copy_id, status, return_date, condition_note) VALUES
(1, 1, 1, 101, 'RETURNED', '2026-12-14', 'Sách nguyên vẹn'),
(2, 1, 2, 102, 'RETURNED', '2026-12-14', 'Sách nguyên vẹn'),
(3, 2, 3, 103, 'BORROWED', NULL, NULL),
(4, 2, 4, 104, 'BORROWED', NULL, NULL),
(5, 3, 5, 105, 'BORROWED', NULL, NULL),
(6, 4, 6, 106, 'RETURNED', '2026-12-18', 'Bìa hơi nhăn nhẹ'),
(7, 5, 7, 107, 'BORROWED', NULL, NULL),
(8, 6, 8, 108, 'RETURNED', '2026-12-17', 'Nguyên vẹn'),
(9, 6, 9, 109, 'DAMAGED', '2026-12-17', 'Rách trang 15'),
(10, 7, 10, 110, 'BORROWED', NULL, NULL),
(11, 8, 11, 111, 'BORROWED', NULL, NULL),
(12, 9, 12, 112, 'BORROWED', NULL, NULL),
(13, 10, 13, 113, 'BORROWED', NULL, NULL),
(14, 10, 14, 114, 'BORROWED', NULL, NULL)
ON DUPLICATE KEY UPDATE condition_note = VALUES(condition_note);

INSERT INTO fines (id, borrow_record_id, borrow_item_id, user_id, amount, reason, status, paid_at, created_at) VALUES
(1, 3, 5, 2, 25000.00, 'OVERDUE', 'UNPAID', NULL, NOW()),
(2, 6, 8, 5, 10000.00, 'OVERDUE', 'PAID', '2026-12-17 14:30:00', NOW()),
(3, 6, 9, 5, 50000.00, 'DAMAGED', 'UNPAID', NULL, NOW()),
(4, 8, 11, 6, 35000.00, 'OVERDUE', 'UNPAID', NULL, NOW())
ON DUPLICATE KEY UPDATE amount = VALUES(amount);

INSERT INTO reservations (id, user_id, book_id, reservation_date, expiry_date, status, note) VALUES
(1, 1, 5, '2026-12-20 09:00:00', '2026-12-23 09:00:00', 'PENDING', 'Đặt trước sách Cơ sở dữ liệu'),
(2, 3, 3, '2026-12-19 10:30:00', '2026-12-22 10:30:00', 'CONFIRMED', 'Đã giữ sách tại quầy'),
(3, 4, 12, '2026-12-15 14:00:00', '2026-12-18 14:00:00', 'EXPIRED', 'Quá hạn nhận sách'),
(4, 5, 1, '2026-12-21 15:00:00', '2026-12-24 15:00:00', 'PENDING', 'Đặt trước sách Spring Boot')
ON DUPLICATE KEY UPDATE note = VALUES(note);
