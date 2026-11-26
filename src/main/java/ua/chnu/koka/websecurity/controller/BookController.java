package ua.chnu.koka.websecurity.controller;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    BookController
  @version  1.0.0
  @since    26.11.2026
*/

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ua.chnu.koka.websecurity.model.Book;
import ua.chnu.koka.websecurity.service.BookService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @GetMapping
    public List<Book> getAll() {
        return bookService.getAll();
    }

    @GetMapping("/{id}")
    public Book getById(@PathVariable String id) {
        return bookService.getById(id);
    }

    @PostMapping
    public Book create(@RequestBody Book book) {
        return bookService.create(book);
    }

    @PutMapping
    public Book update(@RequestBody Book book) {
        return bookService.update(book);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable String id) {
        bookService.delete(id);
    }

    //---------------- role check routes ----------------
    @GetMapping("/hello/user")
    public String helloUser() {
        return "Hello, user!";
    }

    @GetMapping("/hello/admin")
    public String helloAdmin() {
        return "Hello, admin!";
    }

    @GetMapping("/hello/superadmin")
    public String helloSuperadmin() {
        return "Hello, superadmin!";
    }
}
