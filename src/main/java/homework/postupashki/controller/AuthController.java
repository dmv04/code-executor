package homework.postupashki.controller;

import homework.postupashki.model.User;
import homework.postupashki.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/")
public class AuthController {

    @Autowired
    private AuthService authService;

    // Регистрация нового пользователя
    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestBody User user) {
        authService.register(user);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Аутентификация пользователя
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody User user) {
        String token = authService.login(user);
        if (token != null) {
            return ResponseEntity.ok(Map.of("token", token)); // Возвращаем токен в формате JSON
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}