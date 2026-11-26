package ua.chnu.koka.websecurity;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    AccessTests
  @version  1.0.0
  @since    26.11.2026
*/

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ua.chnu.koka.websecurity.model.Book;
import ua.chnu.koka.websecurity.repository.BookRepository;
import ua.chnu.koka.websecurity.user.Role;
import ua.chnu.koka.websecurity.user.User;
import ua.chnu.koka.websecurity.user.UserRepository;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Task 7. Access testing (updated for JWT in Tasks 8-10).
// MongoDB repositories are mocked, so tests run without a database.
@SpringBootTest
class AccessTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private BookRepository bookRepository;

    @MockitoBean
    private UserRepository userRepository;

    private MockMvc mockMvc;

    private static final String BOOK_JSON = """
            {"id":"1","title":"Kobzar","author":"Taras Shevchenko","description":"Poetry"}
            """;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        Book book = new Book("1", "Kobzar", "Taras Shevchenko", "Poetry");
        when(bookRepository.findAll()).thenReturn(List.of(book));
        when(bookRepository.findById("1")).thenReturn(Optional.of(book));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));
        User user = User.builder().id("1").firstName("Olena").lastName("Shevchuk")
                .email("user@chnu.edu.ua").password(passwordEncoder.encode("user"))
                .enabled(true).roles(List.of(Role.USER)).build();
        when(userRepository.findByEmail("user@chnu.edu.ua")).thenReturn(Optional.of(user));
    }

    private String login(String email, String password) throws Exception {
        String body = mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.token");
    }

    @Test
    @WithAnonymousUser
    void whenAnonymousGetsBooksThen401() throws Exception {
        mockMvc.perform(get("/api/v1/books")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithAnonymousUser
    void whenAnonymousOpensIndexThen200() throws Exception {
        mockMvc.perform(get("/index.html")).andExpect(status().isOk());
    }

    @Test
    void whenWrongPasswordThenLoginFails401() throws Exception {
        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"user@chnu.edu.ua\",\"password\":\"wrong\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void whenValidJwtThen200() throws Exception {
        String token = login("user@chnu.edu.ua", "user");
        mockMvc.perform(get("/api/v1/books").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void whenForgedJwtThen401() throws Exception {
        mockMvc.perform(get("/api/v1/books").header("Authorization", "Bearer abc.def.ghi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void whenUserOpensUserRouteThen200() throws Exception {
        mockMvc.perform(get("/api/v1/books/hello/user"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, user!"));
    }

    @Test
    @WithMockUser(username = "user", roles = "USER")
    void whenUserCreatesBookThen403() throws Exception {
        mockMvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void whenAdminUpdatesBookThen200() throws Exception {
        mockMvc.perform(put("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(BOOK_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void whenAdminDeletesBookThen403() throws Exception {
        mockMvc.perform(delete("/api/v1/books/1")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "superadmin", roles = "SUPERADMIN")
    void whenSuperadminDeletesBookThen200() throws Exception {
        mockMvc.perform(delete("/api/v1/books/1")).andExpect(status().isOk());
    }
}
