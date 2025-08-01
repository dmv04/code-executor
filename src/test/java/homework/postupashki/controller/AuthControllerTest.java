package homework.postupashki.controller;

import homework.postupashki.dto.LoginRequest;
import homework.postupashki.dto.RegistrationRequest;
import homework.postupashki.exception.BadRequestException;
import homework.postupashki.exception.ForbiddenException;
import homework.postupashki.exception.UnauthorizedException;
import homework.postupashki.service.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private AuthController authController;

    private final String validUsername = "testuser";
    private final String validPassword = "password123";
    private final String sessionId = "abc123def456";

    private LoginRequest createLoginRequest(String username, String password) {
        LoginRequest request = new LoginRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }

    @Test
    void loginShouldRedirectToRootWhenAuthenticationSucceeds() throws IOException {
        LoginRequest request = createLoginRequest(validUsername, validPassword);

        when(authService.authenticate(validUsername, validPassword)).thenReturn(true);
        when(authService.createAndSaveSession(validUsername)).thenReturn(sessionId);

        authController.login(request, null, response);

        verify(response).addCookie(argThat(cookie -> {
            assertThat(cookie.getName()).isEqualTo("X-Session-ID");
            assertThat(cookie.getValue()).isEqualTo(sessionId);
            assertThat(cookie.getMaxAge()).isEqualTo(30 * 60);
            assertThat(cookie.isHttpOnly()).isTrue();
            assertThat(cookie.getPath()).isEqualTo("/");
            return true;
        }));

        verify(response).sendRedirect("/");
    }

    @Test
    void loginShouldThrowForbiddenExceptionWhenActiveSessionExists() throws IOException {
        LoginRequest request = createLoginRequest(validUsername, validPassword);

        when(authService.isValidSession("existingSession")).thenReturn(true);

        assertThrows(ForbiddenException.class,
                () -> authController.login(request, "existingSession", response));

        verify(response, never()).addCookie(any(Cookie.class));
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    void loginShouldThrowBadRequestWhenCredentialsAreBlank() throws IOException {
        LoginRequest emptyRequest = createLoginRequest("", "");
        LoginRequest nullRequest = new LoginRequest();

        assertThrows(BadRequestException.class, () -> authController.login(emptyRequest, null, response));
        assertThrows(BadRequestException.class, () -> authController.login(nullRequest, null, response));

        verify(response, never()).addCookie(any(Cookie.class));
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    void loginShouldThrowUnauthorizedWhenAuthenticationFails() throws IOException {
        LoginRequest request = createLoginRequest(validUsername, validPassword);

        when(authService.authenticate(validUsername, validPassword)).thenReturn(false);

        assertThrows(UnauthorizedException.class,
                () -> authController.login(request, null, response));

        verify(response, never()).addCookie(any(Cookie.class));
        verify(response, never()).sendRedirect(anyString());
    }

    @Test
    void loginShouldSetSecureFalseForLocalTesting() throws IOException {
        LoginRequest request = createLoginRequest(validUsername, validPassword);

        when(authService.authenticate(validUsername, validPassword)).thenReturn(true);
        when(authService.createAndSaveSession(validUsername)).thenReturn(sessionId);

        authController.login(request, null, response);

        verify(response).addCookie(argThat(cookie -> {
            assertThat(cookie.getSecure()).isFalse();
            return true;
        }));
    }

    @Test
    void registerShouldCallAuthServiceRegisterMethod() {
        RegistrationRequest request = new RegistrationRequest();
        request.setUsername("newuser");
        request.setPassword("password123");
        request.setPasswordConfirmation("password123");
        request.setEmail("newuser@example.com");

        authController.register(request);

        verify(authService, times(1)).register(argThat(user -> user.getUsername().equals("newuser")
            && user.getEmail().equals("newuser@example.com")
            && user.getPassword() != null));
    }

    @Test
    void loginShouldHandleNullRequest() {
        assertThrows(BadRequestException.class,
                () -> authController.login(null, null, response));
    }
}
