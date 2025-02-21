package homework.postupashki;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import homework.postupashki.model.User;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class ApiTests {

    @Autowired
    private MockMvc mockMvc;

    private User userData;

    @BeforeEach
    public void setUp() {
        // Генерация уникального username для каждого теста
        String uniqueUsername = "user_" + UUID.randomUUID();
        String password = "test_password";
        userData = new User(uniqueUsername, password);
    }

    // Метод для преобразования объекта в JSON
    private String asJsonString(Object obj) {
        try {
            return new ObjectMapper().writeValueAsString(obj);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testRegisterUser() throws Exception {
        mockMvc.perform(post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(userData)))
                .andExpect(status().isCreated());
    }

    @Test
    public void testLoginUser() throws Exception {
        // Регистрация пользователя перед тестом
        mockMvc.perform(post("/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(userData)))
                .andExpect(status().isCreated());

        // Выполнение POST-запроса на эндпоинт /login
        MvcResult result = mockMvc.perform(post("/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJsonString(userData)))
                .andExpect(status().isOk()) // Проверка статуса 200 OK
                .andReturn();

        // Получение тела ответа
        String responseBody = result.getResponse().getContentAsString();
        assertNotNull(responseBody);

        // Проверка наличия поля "token" в ответе
        assertTrue(responseBody.contains("\"token\""), "Response does not contain 'token' field");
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