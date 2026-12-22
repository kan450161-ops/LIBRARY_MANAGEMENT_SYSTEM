package com.project.user.dto.event;

import java.time.LocalDate;

/**
 * Sự kiện JSON nhận từ Borrow Service qua RabbitMQ sau khi tạo phiếu mượn thành công.
 *
 * <p>Lưu ý: Đây là message contract dự kiến (chưa xác nhận chính thức với thành viên
 * phụ trách Borrow Service). Trường {@code title} và {@code message} có thể bỏ trống;
 * nếu trống, User Service sẽ tự sinh nội dung mặc định từ các thông tin còn lại.
 */
public record BorrowCreatedEvent(
        String eventId,
        Long borrowRecordId,
        Long userId,
        LocalDate borrowDate,
        LocalDate dueDate,
        Integer itemCount,
        String title,
        String message
) {
}
