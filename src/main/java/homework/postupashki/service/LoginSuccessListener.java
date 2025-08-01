package homework.postupashki.service;

import homework.postupashki.model.User;
import homework.postupashki.repository.UserRepository;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class LoginSuccessListener {

    private final AuthService authService;
    private final UserRepository userRepository;

    @EventListener
    public void onSuccessfulLogin(AuthenticationSuccessEvent event) {
        String username = event.getAuthentication().getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String sessionId = UUID.randomUUID().toString();
        authService.saveSession(sessionId, user);
    }
}
