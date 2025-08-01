package homework.postupashki.controller;

import java.util.Arrays;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import homework.postupashki.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@ControllerAdvice
@RequiredArgsConstructor
public class LayoutController {

    private final AuthService authService;

    @ModelAttribute
    public void addAuthAttributes(Model model, HttpServletRequest request) {

        if (request == null || model == null) {
            throw new IllegalStateException("HttpServletRequest or Model is null!");
        }

        Cookie[] cookies = request.getCookies() != null ? request.getCookies() : new Cookie[0];

        String sessionId = Arrays.stream(cookies)
                .filter(c -> "X-Session-ID".equals(c.getName()))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);

        boolean isAuthenticated = sessionId != null && authService.isValidSession(sessionId);
        String username = isAuthenticated ? authService.getUsernameBySessionId(sessionId) : "Guest";

        model.addAttribute("isAuthenticated", isAuthenticated);
        model.addAttribute("username", username);
    }

}
