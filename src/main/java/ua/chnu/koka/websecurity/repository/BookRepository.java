package ua.chnu.koka.websecurity.repository;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    BookRepository
  @version  1.0.0
  @since    26.11.2026
*/

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import ua.chnu.koka.websecurity.model.Book;

@Repository
public interface BookRepository extends MongoRepository<Book, String> {
}
