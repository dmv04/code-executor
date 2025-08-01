package homework.postupashki.service;

import org.springframework.stereotype.Component;

import com.github.dockerjava.api.command.CreateContainerResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import homework.postupashki.config.DockerConfig;

@Component
public class CodeExecutor {

    private final DockerManager dockerManager;

    private final DockerConfig dockerProperties;

    public CodeExecutor(DockerManager dockerManager, DockerConfig dockerProperties) {
        this.dockerManager = dockerManager;
        this.dockerProperties = dockerProperties;
    }

    public String executeCode(String code, String language, String taskId) {

        try {
            // 1. Создаём контейнер
            CreateContainerResponse container = dockerManager.createContainer(language);
            String containerId = container.getId();

            // 2. Подготавливаем архив с кодом
            byte[] tarArchive = dockerManager.createTarArchive(getFileName(language, code), code);

            // 3. Копируем архив в контейнер
            dockerManager.copyArchiveToContainer(containerId, tarArchive);

            // 4. Запускаем контейнер
            dockerManager.startContainer(containerId, dockerProperties.getConnectionTimeoutSec());

            // 5. Ждём завершения
            dockerManager.waitContainer(containerId, dockerProperties.getConnectionTimeoutSec());

            // 6. Получаем логи
            return dockerManager.getLogs(containerId);

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private String getFileName(String language, String code) {
        return switch (language.toLowerCase()) {
            case "python" -> "code.py";
            case "java" -> extractClassName(code) + ".java";
            case "go" -> "main.go";
            case "cpp" -> "code.cpp";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    public static String extractClassName(String javaCode) {
        Pattern pattern = Pattern.compile(
                "(?s)(?:public|final|abstract|sealed)?\\s*class\\s+([A-Za-z_$][A-Za-z0-9_$]*)");

        Matcher matcher = pattern.matcher(javaCode);
        if (matcher.find()) {
            return matcher.group(1);
        }

        throw new IllegalArgumentException("No valid class definition found in Java code");
    }
}
