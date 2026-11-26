package ua.chnu.koka.websecurity.config;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    AuditionConfiguration
  @version  1.0.0
  @since    26.11.2026
*/

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@Configuration
@EnableMongoAuditing
public class AuditionConfiguration {

    @Bean
    public AuditorAware<String> auditorAware() {
        return new AuditorAwareImpl();
    }
}
