package homework.postupashki.service;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.exception.NotFoundException;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientImpl;
import com.github.dockerjava.zerodep.ZerodepDockerHttpClient;

import homework.postupashki.config.DockerConfig;

import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.HostConfig;

import jakarta.annotation.PostConstruct;
import com.github.dockerjava.api.async.ResultCallback;

import org.apache.commons.compress.archivers.tar.TarArchiveEntry;
import org.apache.commons.compress.archivers.tar.TarArchiveOutputStream;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
public class DockerManager {
    private DockerClient dockerClient;
    private final DockerConfig dockerConfig;

    public DockerManager(DockerConfig dockerConfig) {
        this.dockerConfig = dockerConfig;
    }

    @PostConstruct
    public void init() {
        this.dockerClient = createDockerClient();
    }

    private DockerClient createDockerClient() {
        try {
            DefaultDockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                    .withDockerHost("unix:///var/run/docker.sock")
                    .build();

            return DockerClientImpl.getInstance(
                    config,
                    new ZerodepDockerHttpClient.Builder()
                            .dockerHost(config.getDockerHost())
                            .build());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create Docker client", e);
        }
    }

    public CreateContainerResponse createContainer(String language) {
        String imageName = getImageName(language);
        String[] cmd = getCommand(language);

        long memoryInBytes = (long) dockerConfig.getMemoryLimitMb();

        HostConfig hostConfig = HostConfig.newHostConfig()
                .withMemory(memoryInBytes)
                .withCpuShares(dockerConfig.getCpuShares());

        return dockerClient.createContainerCmd(imageName)
                .withHostConfig(hostConfig)
                .withCmd(cmd)
                .withWorkingDir("/app")
                .exec();
    }

    public void removeContainer(String containerId) {
        try {
            InspectContainerResponse inspect = dockerClient.inspectContainerCmd(containerId).exec();
            if (inspect.getState().getRunning()) {
                dockerClient.stopContainerCmd(containerId).exec();
            }
            dockerClient.removeContainerCmd(containerId).exec();
        } catch (NotFoundException e) {
            System.out.println("Container not found or already removed");
        } catch (Exception e) {
            System.err.println("Error removing container: " + e.getMessage());
        }
    }

    public void startContainer(String containerId, long timeoutSeconds) {
        dockerClient.startContainerCmd(containerId).exec();

        try {
            boolean finished = dockerClient.waitContainerCmd(containerId)
                    .exec(new ResultCallback.Adapter<>())
                    .awaitCompletion(timeoutSeconds, TimeUnit.SECONDS);

            if (!finished) {
                System.out.println("Container took too long. Stopping it...");
                removeContainer(containerId);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while starting container", e);
        }
    }

    public void waitContainer(String containerId, long timeoutSeconds) {
        try {
            dockerClient.waitContainerCmd(containerId)
                    .exec(new ResultCallback.Adapter<>() {
                    })
                    .awaitCompletion(timeoutSeconds, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Timeout waiting for container: " + containerId);
            throw new RuntimeException("Container timed out", e);
        }
    }

    public String getLogs(String containerId) {
        StringBuilder logs = new StringBuilder();
        try (ResultCallback.Adapter<Frame> callback = new ResultCallback.Adapter<>() {
            @Override
            public void onNext(Frame frame) {
                logs.append(new String(frame.getPayload(), StandardCharsets.UTF_8));
            }
        }) {
            dockerClient.logContainerCmd(containerId)
                    .withStdOut(true)
                    .withStdErr(true)
                    .withFollowStream(true)
                    .exec(callback)
                    .awaitCompletion();
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Failed to get logs", e);
        }
        return logs.toString();
    }

    private String getImageName(String language) {
        return switch (language.toLowerCase()) {
            case "python" -> "python:3.9-slim";
            case "java" -> "eclipse-temurin:21-jdk";
            case "go" -> "golang:latest";
            case "cpp" -> "gcc:latest";
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    private String[] getCommand(String language) {
        return switch (language.toLowerCase()) {
            case "python" -> new String[] {"python", "code.py" };
            case "java" -> new String[] {"sh", "-c", "javac *.java && java $(basename *.java .java)" };
            case "go" -> new String[] {"go", "run", "main.go" };
            case "cpp" -> new String[] {"sh", "-c", "g++ code.cpp -o code && ./code" };
            default -> throw new IllegalArgumentException("Unsupported language: " + language);
        };
    }

    public byte[] createTarArchive(String fileName, String content) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (TarArchiveOutputStream tar = new TarArchiveOutputStream(out)) {
            tar.setLongFileMode(TarArchiveOutputStream.LONGFILE_GNU);

            TarArchiveEntry entry = new TarArchiveEntry(fileName);
            byte[] data = content.getBytes();
            entry.setSize(data.length);
            tar.putArchiveEntry(entry);
            tar.write(data);
            tar.closeArchiveEntry();
        }
        return out.toByteArray();
    }

    public void copyArchiveToContainer(String containerId, byte[] tarArchive) {
        dockerClient.copyArchiveToContainerCmd(containerId)
                    .withTarInputStream(new ByteArrayInputStream(tarArchive))
                    .withRemotePath("/app/")
                    .exec();
    }
}
