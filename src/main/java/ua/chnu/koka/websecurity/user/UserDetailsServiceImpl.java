package ua.chnu.koka.websecurity.user;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    UserDetailsServiceImpl
  @version  1.0.0
  @since    26.11.2026
*/

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    // Demo users stored in MongoDB (passwords are BCrypt hashes).
    @PostConstruct
    void init() {
        repository.deleteAll();
        repository.save(user("1", "Olena", "Shevchuk", "user@chnu.edu.ua", "user", Role.USER));
        repository.save(user("2", "Ivan", "Petrenko", "admin@chnu.edu.ua", "admin", Role.ADMIN));
        repository.save(user("3", "Maksym", "Koka", "superadmin@chnu.edu.ua", "superadmin", Role.SUPERADMIN));
    }

    private User user(String id, String first, String last, String email, String password, Role role) {
        return User.builder()
                .id(id)
                .firstName(first)
                .lastName(last)
                .email(email)
                .password(passwordEncoder.encode(password))
                .enabled(true)
                .accountLocked(false)
                .roles(List.of(role))
                .build();
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        return repository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }
}
