package ua.chnu.koka.websecurity.auth;

/*
  @author   Koka Maksym Serhiiovych
  @project  web-security-koka
  @class    AuthenticationController
  @version  1.0.0
  @since    26.11.2026
*/

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ua.chnu.koka.websecurity.jwt.JwtService;
import ua.chnu.koka.websecurity.user.User;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public record AuthenticationRequest(String email, String password) {}

    public record AuthenticationResponse(String token) {}

    // Task 8. POST /auth/authenticate {email, password} -> {token}
    @PostMapping("/authenticate")
    public AuthenticationResponse authenticate(@RequestBody AuthenticationRequest request) {
        var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        User user = (User) auth.getPrincipal();
        String token = jwtService.generateToken(Map.of("fullName", user.getFullName()), user);
        return new AuthenticationResponse(token);
    }
}
