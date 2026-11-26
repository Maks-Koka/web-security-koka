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
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false, of = "id")
@ToString(callSuper = true)
@Document("books")
public class Book extends Auditable {
    @Id
    private String id;
    private String title;
    private String author;
    private String description;
}
