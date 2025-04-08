package homework.postupashki.service;

import java.io.File;
import java.nio.file.Files;
import org.springframework.stereotype.Component;

@Component
public class CodeExecutor {

    private final DockerManager dockerManager;
    private final CodeCompiler codeCompiler;
    private final CodeRunner codeRunner;

    public CodeExecutor(DockerManager dockerManager, CodeCompiler codeCompiler, CodeRunner codeRunner) {
        this.dockerManager = dockerManager;
        this.codeCompiler = codeCompiler;
        this.codeRunner = codeRunner;
    }

    public String executeCode(String code, String language) {
        try {
            File tempFile = File.createTempFile("temp_code", "." + getFileExtension(language));
            Files.write(tempFile.toPath(), code.getBytes());

            String outputPath = "/app/output";
            if ("cpp".equalsIgnoreCase(language) || "c".equalsIgnoreCase(language)) {
                codeCompiler.compileCode(language, tempFile.getAbsolutePath(), outputPath);
            } else if ("python".equalsIgnoreCase(language)) {
                codeCompiler.compileCode(language, tempFile.getAbsolutePath(), null);
            }
            Thread.sleep(2500);            
            String result = codeRunner.runCode(language, tempFile.getAbsolutePath());
            return result;
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private String getFileExtension(String language) {
        switch (language.toLowerCase()) {
            case "python":
                return "py";
            case "cpp":
                return "cpp";
            case "c":
                return "c";
            default:
                throw new IllegalArgumentException("Unsupported language: " + language);
        }
    }
}