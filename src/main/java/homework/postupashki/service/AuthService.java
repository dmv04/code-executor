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

    public Map<String, User> getUsers() {
        return users;
    }

    public User findById(UUID id){
        for (User user : users.values()) {
            if(user.getId().equals(id)) {
                return user;
            }            
        }
        return null;
    }

    // Регистрация нового пользователя
    public void register(String username, String password) {
        if (username == null || password == null) {
            throw new IllegalArgumentException("Invalid user data");
        }
        if (users.containsKey(username)) {
            throw new IllegalArgumentException("Username already exists");
        }

        users.put(username, new User(username, password));
    }

    // Аутентификация пользователя
    public String login(String username, String password) {
        if (username == null || password == null) {
            return null; // Невалидные данные
        }

        User registeredUser = users.get(username);
        if (registeredUser != null && registeredUser.getPassword().equals(password)) {
            String token = generateUniqueToken(); // Генерация уникального токена
            tokens.put(token, username); // Сохранение токена
            return token;
        }
        return null; // Неверные учетные данные
    }

    private String generateUniqueToken() {
        String token;
        do {
            token = UUID.randomUUID().toString(); // Генерируем новый UUID
        } while (tokens.keySet().contains(token)); // Проверяем, не используется ли этот токен уже
        return token;
    }

    // Проверка валидности токена
    public boolean validateToken(String token) {
        return tokens.containsKey(token);
    }
}