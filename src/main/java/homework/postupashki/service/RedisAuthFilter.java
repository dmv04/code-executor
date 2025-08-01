package homework.postupashki.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import homework.postupashki.model.User;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
@AllArgsConstructor
public class RedisAuthFilter extends OncePerRequestFilter {

    private final AuthService authService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        System.out.println("🌀 RedisAuthFilter: " + request.getMethod() + " " + request.getRequestURI());

        String uri = request.getRequestURI();

        // Пропускаем эти пути без проверки сессии
        if (shouldNotBeFiltered(uri)) {
            filterChain.doFilter(request, response);
            return;
        }

        String sessionId = getSessionIdFromCookie(request);

        if ("/logout".equals(request.getRequestURI())) {
            filterChain.doFilter(request, response);
            return;
        }

        if (sessionId != null && authService.isValidSession(sessionId)) {
            User user = authService.getUserBySessionId(sessionId);

            var authentication = new UsernamePasswordAuthenticationToken(
                    user.getUsername(), null, new ArrayList<>());
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        if (SecurityContextHolder.getContext().getAuthentication() == null) {
            if (!response.isCommitted()) {
                // Проверяем, это API запрос или HTML
                if (isApiRequest(request)) {
                    response.sendError(HttpStatus.FORBIDDEN.value(), "Access denied");
                } else {
                    request.getSession().setAttribute("REDIRECT_URL", uri);
                    response.sendRedirect("/login");
                }
            }
            return;
        }

        filterChain.doFilter(request, response);
    }

    // Пути, которые не требуют аутентификации
    private boolean shouldNotBeFiltered(String uri) {
        return uri.equals("/") || uri.equals("/login") || uri.equals("/register")
                || uri.startsWith("/css/") || uri.startsWith("/js/")
                || uri.startsWith("/v3/api-docs") || uri.startsWith("/swagger-ui/")
                || uri.startsWith("/openapi.yml") || uri.startsWith("/logout")
                || uri.startsWith("/login?logout");
    }

    // Получаем X-Session-ID из кук
    private String getSessionIdFromCookie(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        return Arrays.stream(cookies)
                .filter(c -> c.getName().equals("X-Session-ID"))
                .map(Cookie::getValue)
                .findFirst()
                .orElse(null);
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String contentType = request.getHeader("Content-Type");
        return (accept != null && accept.contains("application/json"))
            || (contentType != null && contentType.contains("application/json"))
            || request.getRequestURI().startsWith("/api/")
            || request.getRequestURI().startsWith("/submit-code");
    }
}
