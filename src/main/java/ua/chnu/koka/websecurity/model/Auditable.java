package ua.chnu.koka.websecurity.model;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    Auditable
  @version  1.0.0
  @since    26.11.2026
*/

import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.annotation.Version;

import java.time.LocalDateTime;

// Task 4. Audit fields filled automatically by Spring Data MongoDB auditing.
@Data
public abstract class Auditable {
    @CreatedDate
    private LocalDateTime createdDate;
    @CreatedBy
    private String createdBy;
    @LastModifiedDate
    private LocalDateTime lastModifiedDate;
    @LastModifiedBy
    private String lastModifiedBy;
    @Version
    private Long version;
}
