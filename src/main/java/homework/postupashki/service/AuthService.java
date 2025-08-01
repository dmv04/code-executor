package homework.postupashki.service;

import homework.postupashki.exception.BadRequestException;
import homework.postupashki.exception.UserAlreadyExistsException;
import homework.postupashki.model.User;
import homework.postupashki.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang3.SerializationException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final RedisTemplate<String, User> redisTemplate;

    public void register(User user) {

        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BadRequestException("Username and password are required");
        }

        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new UserAlreadyExistsException("Username already taken");
        }

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new UserAlreadyExistsException("Email already registered");
        }

        try {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            userRepository.save(user);
        } catch (Exception e) {
            throw new RuntimeException("Registration failed", e); // 500
        }
    }

    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        String sessionId = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(
                sessionId,
                user,
                30,
                TimeUnit.MINUTES);

        System.out.println("Session saved: " + sessionId);
        return sessionId;
    }

    public void saveSession(String sessionId, User user) {
        redisTemplate.opsForValue().set(sessionId, user, 30, TimeUnit.MINUTES);
    }

    public User getUserBySessionId(String sessionId) {
        return redisTemplate.opsForValue().get(sessionId);
    }

    public boolean isValidSession(String sessionId) {
        return redisTemplate.hasKey(sessionId);
    }

    public String getUsernameBySessionId(String sessionId) {
        User user = redisTemplate.opsForValue().get(sessionId);
        if (user != null) {
            return user.getUsername();
        }
        return null;
    }

    public boolean authenticate(String username, String password) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        return userOpt.map(user -> passwordEncoder.matches(password, user.getPassword())).orElse(false);
    }

    public String createAndSaveSession(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String sessionId = UUID.randomUUID().toString();
        try {
            redisTemplate.opsForValue().set(sessionId, user, 30, TimeUnit.MINUTES);
            System.out.println("Successfully stored in Redis: " + sessionId);
        } catch (Exception e) {
            System.err.println("Failed to store in Redis:");
            e.printStackTrace();

            // Дополнительная диагностика
            if (e instanceof SerializationException) {
                System.err.println("Serialization problem with user object");
                try {
                    new ObjectMapper().writeValueAsString(user); // Проверка сериализации Jackson
                } catch (JsonProcessingException jpe) {
                    jpe.printStackTrace();
                }
            }
        }
        return sessionId;
    }

    public void logout(String sessionId) {
        if (sessionId != null && !sessionId.isEmpty()) {
            redisTemplate.delete(sessionId);
            System.out.println("Session deleted: " + sessionId);
        }
    }
}
