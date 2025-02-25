package homework.postupashki.controller;

import homework.postupashki.model.User;
import homework.postupashki.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/")
public class AuthController {

    @Autowired
    private AuthService authService;

    // Регистрация нового пользователя

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUser(@PathVariable("id") UUID id) {
        var user = authService.findById(id);
        return user != null ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }

    @GetMapping("/users")
    public ResponseEntity<Map<String, User>> getAllUsers() {
        var users = authService.getUsers();
        return ResponseEntity.ok(users);
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@RequestParam("username") String username, @RequestParam("password") String password) {
        authService.register(username, password);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    // Аутентификация пользователя
    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestParam("username") String username, @RequestParam("password") String password) {
        String token = authService.login(username, password);
        if (token != null) {
            return ResponseEntity.ok(Map.of("token", token)); // Возвращаем токен в формате JSON
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
    }
}