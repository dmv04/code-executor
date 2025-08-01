package homework.postupashki.controller;

import homework.postupashki.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;

import org.springframework.web.bind.annotation.RequestBody;

import homework.postupashki.dto.LoginRequest;
import homework.postupashki.dto.RegistrationRequest;
import homework.postupashki.exception.BadRequestException;
import homework.postupashki.exception.UnauthorizedException;
import homework.postupashki.exception.UserAlreadyExistsException;
import homework.postupashki.model.User;
import homework.postupashki.exception.ForbiddenException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE,
        produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> register(@RequestBody RegistrationRequest request) {
        try {
            if (request.getPassword() == null || !request.getPassword().equals(request.getPasswordConfirmation())) {
                return ResponseEntity.badRequest().body(
                        Map.of("error", "Password mismatch"));
            }

            User user = new User();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword(request.getPassword());

            authService.register(user);

            return ResponseEntity.ok(
                    Map.of("message", "Registration successful"));
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(
                    Map.of("error", e.getMessage()));
        }
    }

    @Operation(summary = "User login")
    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public void login(
            @RequestBody LoginRequest loginRequest,
            @CookieValue(value = "X-Session-ID", required = false) String existingSession,
            HttpServletResponse response) throws IOException {

        if (loginRequest == null) {
            throw new BadRequestException("Login request cannot be null");
        }

        // 403 - Если уже есть активная сессия
        if (existingSession != null && authService.isValidSession(existingSession)) {
            throw new ForbiddenException("Already logged in");
        }

        // 400 - Проверка параметров
        if (loginRequest.getUsername() == null || loginRequest.getUsername().isBlank()
            || loginRequest.getPassword() == null || loginRequest.getPassword().isBlank()) {
            throw new BadRequestException("Username and password are required");
        }

        // 401 - Проверка аутентификации
        if (!authService.authenticate(loginRequest.getUsername(), loginRequest.getPassword())) {
            throw new UnauthorizedException("Invalid credentials");
        }

        try {
            // Создание сессии
            String sessionId = authService.createAndSaveSession(loginRequest.getUsername());

            // Установка куки и редирект
            response.addCookie(createSessionCookie(sessionId));
            response.sendRedirect("/");

        } catch (Exception e) {
            throw new RuntimeException("Login processing error", e); // 500
        }
    }

    private Cookie createSessionCookie(String sessionId) {
        Cookie cookie = new Cookie("X-Session-ID", sessionId);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(30 * 60);
        return cookie;
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request,
            HttpServletResponse response) {
        // Очистка Redis
        Arrays.stream(request.getCookies())
                .filter(c -> "X-Session-ID".equals(c.getName()))
                .findFirst()
                .ifPresent(c -> authService.logout(c.getValue()));

        // Очистка куки
        Cookie cookie = new Cookie("X-Session-ID", null);
        cookie.setPath("/");
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return "redirect:/login?logout";
    }
}
