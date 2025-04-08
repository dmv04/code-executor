package homework.postupashki.service;

import java.io.File;

import org.springframework.stereotype.Component;

import com.github.dockerjava.api.command.CreateContainerResponse;

@Component
public class CodeCompiler {

    private final DockerManager dockerManager;

    public CodeCompiler(DockerManager dockerManager) {
        this.dockerManager = dockerManager;
    }

    public boolean compileCode(String language, String codeFilePath, String outputFilePath) {
        String imageName = null;
        String[] compileCmd = null;

        switch (language.toLowerCase()) {
            case "python":
                imageName = "python:3.9-slim";
                compileCmd = new String[]{"python", "-m", "py_compile", "/app/" + new File(codeFilePath).getName()};
                break;
            case "cpp":
            case "c":
                imageName = "gcc:latest";
                compileCmd = new String[]{"g++", "/app/" + new File(codeFilePath).getName(), "-o", outputFilePath};
                break;
            default:
                throw new IllegalArgumentException("Unsupported language: " + language);
        }

        dockerManager.pullImageIfNeeded(imageName);

        CreateContainerResponse compileContainer = dockerManager.createContainer(
                imageName,
                compileCmd,
                new File(codeFilePath).getParent()
        );

        dockerManager.startContainer(compileContainer.getId());
        String logs = dockerManager.getLogs(compileContainer.getId());
        dockerManager.removeContainer(compileContainer.getId());

        if (!logs.isEmpty()) {
            throw new RuntimeException("Compilation Error:\n" + logs);
        }

        return true;
    }
}
