package com.project.borrow.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "borrow_items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BorrowItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrow_record_id", nullable = false)
    private BorrowRecord borrowRecord;

    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "book_copy_id", nullable = false)
    private Long bookCopyId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BorrowItemStatus status;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @Column(name = "condition_note", length = 255)
    private String conditionNote;

    @PrePersist
    protected void onCreate() {
        if (this.status == null) {
            this.status = BorrowItemStatus.BORROWED;
        }
    }
}
