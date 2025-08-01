package homework.postupashki.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.ui.Model;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import homework.postupashki.service.AuthService;

import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class LayoutControllerTest {

    @InjectMocks
    private LayoutController layoutController;

    @Mock
    private AuthService authService;

    @Mock
    private HttpServletRequest request;

    @Mock
    private Model model;

    @Test
    void addAuthAttributesShouldSetGuestWhenNoSessionCookie() {
        when(request.getCookies()).thenReturn(null);

        layoutController.addAuthAttributes(model, request);

        verify(model).addAttribute("isAuthenticated", false);
        verify(model).addAttribute("username", "Guest");
    }

    @Test
    void addAuthAttributesShouldSetUserWhenValidSessionCookie() throws Exception {
        Cookie sessionCookie = new Cookie("X-Session-ID", "abc123def456");

        when(request.getCookies()).thenReturn(new Cookie[] {sessionCookie });
        when(authService.isValidSession("abc123def456")).thenReturn(true);
        when(authService.getUsernameBySessionId("abc123def456")).thenReturn("alice");

        layoutController.addAuthAttributes(model, request);

        verify(model).addAttribute("isAuthenticated", true);
        verify(model).addAttribute("username", "alice");
    }

    @Test
    void addAuthAttributesShouldSetGuestWhenInvalidSessionCookie() throws Exception {
        Cookie sessionCookie = new Cookie("X-Session-ID", "invalid-session-id");

        when(request.getCookies()).thenReturn(new Cookie[] {sessionCookie });
        when(authService.isValidSession("invalid-session-id")).thenReturn(false);

        layoutController.addAuthAttributes(model, request);

        verify(model).addAttribute("isAuthenticated", false);
        verify(model).addAttribute("username", "Guest");
    }
}
