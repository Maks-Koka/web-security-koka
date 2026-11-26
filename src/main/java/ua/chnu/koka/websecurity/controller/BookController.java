package ua.chnu.koka.websecurity.controller;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    BookController
  @version  1.0.0
  @since    26.11.2026
*/

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ua.chnu.koka.websecurity.model.AuditNote;
import ua.chnu.koka.websecurity.model.Book;
import ua.chnu.koka.websecurity.service.BookService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'SUPERADMIN')")
    @GetMapping
    public List<Book> getAll() {
        return bookService.getAll();
    }

    @PreAuthorize("hasAnyRole('USER', 'ADMIN', 'SUPERADMIN')")
    @GetMapping("/{id}")
    public Book getById(@PathVariable String id) {
        return bookService.getById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    @PostMapping
    public Book create(@RequestBody Book book) {
        return bookService.create(book);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    @PutMapping
    public Book update(@RequestBody Book book) {
        return bookService.update(book);
    }

    @PreAuthorize("hasRole('SUPERADMIN')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        bookService.delete(id);
    }

    //---------------- audit notes (Task 10) ----------------
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    @GetMapping("/audit")
    public List<AuditNote> getAuditNotes() {
        return bookService.getAll().stream().map(AuditNote::of).toList();
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    @GetMapping("/{id}/audit")
    public AuditNote getAuditNote(@PathVariable String id) {
        Book book = bookService.getById(id);
        return book == null ? null : AuditNote.of(book);
    }

    //---------------- role check routes ----------------
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/hello/user")
    public String helloUser() {
        return "Hello, user!";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/hello/admin")
    public String helloAdmin() {
        return "Hello, admin!";
    }

    @PreAuthorize("hasRole('SUPERADMIN')")
    @GetMapping("/hello/superadmin")
    public String helloSuperadmin() {
        return "Hello, superadmin!";
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERADMIN')")
    @GetMapping("/hello/staff")
    public String helloStaff() {
        return "Hello, staff!";
    }

    @GetMapping("/hello/anybody")
    public String helloAnybody() {
        return "Hello, any authenticated user!";
    }
}
