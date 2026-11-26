package ua.chnu.koka.websecurity.model;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    Book
  @version  1.0.0
  @since    26.11.2026
*/

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document("books")
public class Book {
    @Id
    private String id;
    private String title;
    private String author;
    private String description;
}
