package homework.postupashki.service;

import java.io.File;

import org.springframework.stereotype.Component;

import com.github.dockerjava.api.command.CreateContainerResponse;

@Component
public class CodeRunner {

    private final DockerManager dockerManager;

    public CodeRunner(DockerManager dockerManager) {
        this.dockerManager = dockerManager;
    }

    public String runCode(String language, String executablePath) {
        String imageName = null;
        String[] runCmd = null;

        switch (language.toLowerCase()) {
            case "python":
                imageName = "python:3.9-slim";
                runCmd = new String[]{"python", "/app/" + new File(executablePath).getName()};
                break;
            case "cpp":
            case "c":
                imageName = "gcc:latest";
                runCmd = new String[]{"/app/output"};
                break;
            default:
                throw new IllegalArgumentException("Unsupported language: " + language);
        }

        dockerManager.pullImageIfNeeded(imageName);

        CreateContainerResponse runContainer = dockerManager.createContainer(
                imageName,
                runCmd,
                new File(executablePath).getParent()
        );

        dockerManager.startContainer(runContainer.getId());
        String logs = dockerManager.getLogs(runContainer.getId());
        dockerManager.removeContainer(runContainer.getId());

        return logs;
    }
}
