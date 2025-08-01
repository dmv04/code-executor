package homework.postupashki.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.hamcrest.Matchers.containsString;

import homework.postupashki.config.TestConfig;
import homework.postupashki.dto.CodeTaskMessage;
import homework.postupashki.model.CodeExecutionResult;
import homework.postupashki.model.User;
import homework.postupashki.repository.CodeExecutionResultRepository;
import homework.postupashki.repository.UserRepository;
import homework.postupashki.service.AuthService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import jakarta.servlet.http.Cookie;

import java.util.Optional;
import java.util.UUID;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestConfig.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.main.allow-bean-definition-overriding=true"
})
public class CodeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CodeExecutionResultRepository resultRepository;

    @Autowired
    private AuthService authService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    private final String testUsername = "testuser";
    private final String testPassword = "password";
    private final String testSessionId = "test-session-id";

    @BeforeEach
    void setUp() {
        User mockUser = new User();
        mockUser.setUsername(testUsername);
        mockUser.setPassword(testPassword);

        when(userRepository.findByUsername(testUsername)).thenReturn(Optional.of(mockUser));
        when(authService.createAndSaveSession(testUsername)).thenReturn(testSessionId);
        when(authService.getUsernameBySessionId(testSessionId)).thenReturn(testUsername);

        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(
            new UsernamePasswordAuthenticationToken(testUsername, null));
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @WithMockUser
    void testPythonCodeSubmissionWithLogin() throws Exception {
        String codeRequest = "{\"code\":\"print(2+2)\", \"language\":\"python\"}";

        mockMvc.perform(post("/submit-code")
            .cookie(new Cookie("X-Session-ID", testSessionId))
            .contentType(MediaType.APPLICATION_JSON)
            .content(codeRequest))
            .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void testPythonCodeExecution() throws Exception {
        String taskId = UUID.randomUUID().toString();
        CodeExecutionResult mockResult = new CodeExecutionResult(taskId, "4");

        when(resultRepository.findById(taskId)).thenReturn(Optional.of(mockResult));

        mockMvc.perform(
            get("/check-result/" + taskId)
                .cookie(new Cookie("X-Session-ID", testSessionId)))
            .andExpect(status().isOk())
            .andExpect(content().string("4"));
    }

    @Test
    @WithMockUser
    void testCppCodeExecution() throws Exception {
        String taskId = UUID.randomUUID().toString();
        CodeExecutionResult mockResult = new CodeExecutionResult(taskId, "6");

        when(resultRepository.findById(taskId)).thenReturn(Optional.of(mockResult));

        mockMvc.perform(
            get("/check-result/" + taskId)
                .cookie(new Cookie("X-Session-ID", testSessionId)))
            .andExpect(status().isOk())
            .andExpect(content().string("6"));
    }

    @Test
    @WithMockUser
    void testJavaCodeExecution() throws Exception {
        String taskId = UUID.randomUUID().toString();
        CodeExecutionResult mockResult = new CodeExecutionResult(taskId, "10");

        when(resultRepository.findById(taskId)).thenReturn(Optional.of(mockResult));

        mockMvc.perform(
            get("/check-result/" + taskId)
                .cookie(new Cookie("X-Session-ID", testSessionId)))
            .andExpect(status().isOk())
            .andExpect(content().string("10"));
    }

    @Test
    @WithMockUser
    void testGoCodeExecution() throws Exception {
        String taskId = UUID.randomUUID().toString();
        CodeExecutionResult mockResult = new CodeExecutionResult(taskId, "14");

        when(resultRepository.findById(taskId)).thenReturn(Optional.of(mockResult));

        mockMvc.perform(
            get("/check-result/" + taskId)
                .cookie(new Cookie("X-Session-ID", testSessionId)))
            .andExpect(status().isOk())
            .andExpect(content().string("14"));
    }

    @Test
    @WithMockUser
    void testCheckResultNotFound() throws Exception {
        String taskId = "non-existent-id";

        when(resultRepository.findById(taskId)).thenReturn(Optional.empty());

        mockMvc.perform(
            get("/check-result/" + taskId)
                .cookie(new Cookie("X-Session-ID", testSessionId)))
            .andExpect(status().isNotFound())
            .andExpect(content().string("Result not found"));
    }

    @Test
    @WithMockUser
    void testInvalidCodeSubmissionEmptyCode() throws Exception {
        String invalidRequest = "{\"code\":\"\", \"language\":\"python\"}";

        mockMvc.perform(
            post("/submit-code")
                .cookie(new Cookie("X-Session-ID", testSessionId))
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void testInvalidCodeSubmissionMissingLanguage() throws Exception {
        String invalidRequest = "{\"code\":\"print(2+2)\"}";

        mockMvc.perform(
            post("/submit-code")
                .cookie(new Cookie("X-Session-ID", testSessionId))
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
            .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void testRabbitMqErrorHandling() throws Exception {
        String codeRequest = "{\"code\":\"print(2+2)\", \"language\":\"python\"}";

        doThrow(new AmqpException("RabbitMQ error"))
            .when(rabbitTemplate)
            .convertAndSend(eq("code_submission_queue"), any(CodeTaskMessage.class));

        mockMvc.perform(
            post("/submit-code")
                .cookie(new Cookie("X-Session-ID", testSessionId))
                .contentType(MediaType.APPLICATION_JSON)
                .content(codeRequest))
            .andExpect(status().isInternalServerError())
            .andExpect(content().string(containsString("RabbitMQ error")));
    }

    @Test
    void testUnauthorizedCodeSubmission() throws Exception {
        String codeRequest = "{\"code\":\"print(2+2)\", \"language\":\"python\"}";

        mockMvc.perform(
            post("/submit-code")
                .contentType(MediaType.APPLICATION_JSON)
                .content(codeRequest))
            .andExpect(status().isForbidden());
    }
}
