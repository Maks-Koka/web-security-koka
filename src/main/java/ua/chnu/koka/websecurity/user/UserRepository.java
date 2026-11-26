package ua.chnu.koka.websecurity.user;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    UserRepository
  @version  1.0.0
  @since    26.11.2026
*/

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
}
