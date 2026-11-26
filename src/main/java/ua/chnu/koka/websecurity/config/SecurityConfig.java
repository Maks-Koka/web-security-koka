package ua.chnu.koka.websecurity.config;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    SecurityConfig
  @version  1.0.0
  @since    26.11.2026
*/

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Task 3. Every request must be authenticated with HTTP Basic.
    // CSRF is disabled: the API is called by http-clients (not browser forms),
    // otherwise POST/PUT/DELETE would be rejected with 403.
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }
}
