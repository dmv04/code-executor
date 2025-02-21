package homework.postupashki.service;

import homework.postupashki.model.User;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AuthService {

    // Хранилище пользователей (username -> User)
    private final Map<String, User> users = new HashMap<>();

    // Хранилище токенов (token -> username)
    private final Map<String, String> tokens = new HashMap<>();

    // Регистрация нового пользователя
    public void register(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null) {
            throw new IllegalArgumentException("Invalid user data");
        }
        if (users.containsKey(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists");
        }
        users.put(user.getUsername(), user);
    }

    // Аутентификация пользователя
    public String login(User user) {
        if (user == null || user.getUsername() == null || user.getPassword() == null) {
            return null; // Невалидные данные
        }

        User registeredUser = users.get(user.getUsername());
        if (registeredUser != null && registeredUser.getPassword().equals(user.getPassword())) {
            String token = UUID.randomUUID().toString(); // Генерация уникального токена
            tokens.put(token, user.getUsername()); // Сохранение токена
            return token;
        }
        return null; // Неверные учетные данные
    }

    // Проверка валидности токена
    public boolean validateToken(String token) {
        return tokens.containsKey(token);
    }
}