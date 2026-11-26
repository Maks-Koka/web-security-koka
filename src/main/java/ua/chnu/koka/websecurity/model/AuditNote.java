package ua.chnu.koka.websecurity.model;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    AuditNote
  @version  1.0.0
  @since    26.11.2026
*/

import java.time.LocalDateTime;

// Task 10. Audit note of a book: who and when created / changed it.
public record AuditNote(String bookId,
                        String title,
                        String createdBy,
                        LocalDateTime createdDate,
                        String lastModifiedBy,
                        LocalDateTime lastModifiedDate,
                        Long version) {

    public static AuditNote of(Book book) {
        return new AuditNote(book.getId(), book.getTitle(),
                book.getCreatedBy(), book.getCreatedDate(),
                book.getLastModifiedBy(), book.getLastModifiedDate(),
                book.getVersion());
    }
}
