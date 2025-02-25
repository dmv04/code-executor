package homework.postupashki;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import homework.postupashki.model.User;
import homework.postupashki.service.AuthService;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ApiTests {

    @Autowired
    private MockMvc mockMvc;

    @SuppressWarnings("removal")
    @MockBean
    private AuthService authService;

    private User userData;
    private String testToken = UUID.randomUUID().toString();

    @BeforeEach
    public void setUp() {
        // Генерация уникального username для каждого теста
        String uniqueUsername = "user_" + UUID.randomUUID();
        String password = "test_password";
        userData = new User(uniqueUsername, password);
    }

    @Test
    public void testGetUser_Success() throws Exception {
        // Настройка мока: когда вызывается findById, возвращается testUser
        when(authService.findById(userData.getId())).thenReturn(userData);

        // Отправляем GET-запрос
        mockMvc.perform(get("/users/" + userData.getId())
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // Проверяем статус 200 OK
                .andExpect(jsonPath("$.id").value(userData.getId().toString())) // Проверяем поле id
                .andExpect(jsonPath("$.username").value(userData.getUsername()))
                .andExpect(jsonPath("$.password").value(userData.getPassword()));

        // Проверяем, что метод findById был вызван один раз с правильным ID
        verify(authService, times(1)).findById(userData.getId());
    }

    /**
     * Тест получения несуществующего пользователя
     */
    @Test
    public void testGetUser_NotFound() throws Exception {
        // Настройка мока: когда вызывается findById, возвращается null
        UUID nonExistentId = UUID.fromString("00000000-0000-0000-0000-000000000000");
        when(authService.findById(nonExistentId)).thenReturn(null);

        // Отправляем GET-запрос
        mockMvc.perform(get("/users/" + nonExistentId)
                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound()); // Проверяем статус 404 Not Found

        // Проверяем, что метод findById был вызван один раз с правильным ID
        verify(authService, times(1)).findById(nonExistentId);
    }

    @Test
    public void testRegisterUser() throws Exception {
        // Настройка мока: имитируем успешную регистрацию
        doNothing().when(authService).register(Mockito.anyString(), Mockito.anyString());

        // Отправляем POST-запрос с параметрами username и password
        mockMvc.perform(post("/register")
                .param("username", userData.getUsername()) // Передаем username
                .param("password", userData.getPassword()) // Передаем password
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)) // Указываем тип контента
                .andExpect(status().isCreated()) // Проверяем статус 201 Created
                .andExpect(MockMvcResultMatchers.content().string("")); // Проверяем, что тело ответа пустое

        // Проверяем, что метод register был вызван один раз с правильными параметрами
        Mockito.verify(authService, Mockito.times(1)).register(userData.getUsername(), userData.getPassword());
    }

    @Test
    public void testLoginUser() throws Exception {

        mockMvc.perform(post("/register")
                .param("username", userData.getUsername()) // Передаем username
                .param("password", userData.getPassword()) // Передаем password
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)) // Указываем тип контента
                .andExpect(status().isCreated()) // Проверяем статус 201 Created
                .andExpect(MockMvcResultMatchers.content().string(""));

        when(authService.login(userData.getUsername(), userData.getPassword())).thenReturn(testToken);

        mockMvc.perform(post("/login")
                .param("username", userData.getUsername()) // Корректный username
                .param("password", userData.getPassword()) // Корректный password
                .contentType(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(status().isOk()) // Проверяем статус 200 OK
                .andExpect(jsonPath("$.token").value(testToken)) // Проверяем, что токен соответствует ожидаемому
                .andExpect(content().contentType(MediaType.APPLICATION_JSON)); // Проверяем тип контента

        // Проверяем, что метод login был вызван с правильными параметрами
        verify(authService, times(1)).login(userData.getUsername(), userData.getPassword());
    }

    @Test
    public void testCreateTask() throws Exception {
        MvcResult result = mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        assertNotNull(responseBody);
        assertTrue(responseBody.contains("task_id"));
    }

    @Test
    public void testTaskStatusAndResult() throws Exception {
        // Создаем задачу
        MvcResult createTaskResult = mockMvc.perform(post("/task")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andReturn();

        String taskId = new ObjectMapper().readTree(createTaskResult.getResponse().getContentAsString())
                .get("task_id").asText();

        // Проверяем статус задачи
        while (true) {
            MvcResult statusResult = mockMvc.perform(get("/status/" + taskId))
                    .andExpect(status().isOk())
                    .andReturn();

            String status = new ObjectMapper().readTree(statusResult.getResponse().getContentAsString())
                    .get("status").asText();

            if ("ready".equals(status)) {
                break;
            }
            assertEquals("in_progress", status, "Undefined status: " + status);

            Thread.sleep(1000); // Ждем 1 секунду
        }

        // Получаем результат задачи
        mockMvc.perform(get("/result/" + taskId))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("result")));
    }

    @Test
    public void testTaskNotFound() throws Exception {
        String invalidTaskId = UUID.randomUUID().toString();

        mockMvc.perform(get("/status/" + invalidTaskId))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/result/" + invalidTaskId))
                .andExpect(status().isNotFound());
    }
}