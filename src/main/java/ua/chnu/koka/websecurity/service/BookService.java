package ua.chnu.koka.websecurity.service;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    BookService
  @version  1.0.0
  @since    26.11.2026
*/

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ua.chnu.koka.websecurity.model.Book;
import ua.chnu.koka.websecurity.repository.BookRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    @PostConstruct
    void init() {
        bookRepository.deleteAll();
        List.of(
                new Book("1", "Kobzar", "Taras Shevchenko", "Poetry collection"),
                new Book("2", "Tini zabutykh predkiv", "Mykhailo Kotsiubynskyi", "Novella"),
                new Book("3", "Lisova pisnia", "Lesia Ukrainka", "Drama-feeria")
        ).forEach(bookRepository::save);
    }

    public List<Book> getAll() {
        return bookRepository.findAll();
    }

    public Book getById(String id) {
        return bookRepository.findById(id).orElse(null);
    }

    public Book create(Book book) {
        book.setId(null);
        return bookRepository.save(book);
    }

    public Book update(Book book) {
        Book existing = bookRepository.findById(book.getId()).orElse(null);
        if (existing == null) {
            return null;
        }
        existing.setTitle(book.getTitle());
        existing.setAuthor(book.getAuthor());
        existing.setDescription(book.getDescription());
        return bookRepository.save(existing);
    }

    public void delete(String id) {
        bookRepository.deleteById(id);
    }
}
