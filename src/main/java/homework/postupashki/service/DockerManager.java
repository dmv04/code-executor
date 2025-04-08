package homework.postupashki.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

import org.springframework.stereotype.Component;

import com.github.dockerjava.api.DockerClient;
import com.github.dockerjava.core.DefaultDockerClientConfig;
import com.github.dockerjava.core.DockerClientBuilder;
import com.github.dockerjava.core.DockerClientConfig;
import com.github.dockerjava.httpclient5.ApacheDockerHttpClient;
import com.github.dockerjava.api.command.CreateContainerResponse;
import com.github.dockerjava.api.command.InspectContainerResponse;
import com.github.dockerjava.api.command.PullImageResultCallback;
import com.github.dockerjava.api.exception.NotFoundException;
import com.github.dockerjava.api.model.Bind;
import com.github.dockerjava.api.model.Frame;
import com.github.dockerjava.api.model.Volume;
import com.github.dockerjava.api.async.ResultCallback;

@Component
public class DockerManager {

    private static DockerClient dockerClient;

    // Приватный конструктор для предотвращения создания экземпляров
    private DockerManager() {}

    public static synchronized DockerClient getDockerClient() {
        if (dockerClient == null) {
            dockerClient = createDockerClient();
        }
        return dockerClient;
    }

    private static DockerClient createDockerClient() {
        DockerClientConfig config = DefaultDockerClientConfig.createDefaultConfigBuilder()
                .withDockerHost("tcp://localhost:2375")
                .build();

        ApacheDockerHttpClient httpClient = new ApacheDockerHttpClient.Builder()
                .dockerHost(config.getDockerHost())
                .sslConfig(config.getSSLConfig())
                .maxConnections(100)
                .connectionTimeout(Duration.ofSeconds(30))
                .responseTimeout(Duration.ofSeconds(45))
                .build();

        return DockerClientBuilder.getInstance(config)
                .withDockerHttpClient(httpClient)
                .build();
    }

    public static void closeDockerClient() {
        if (dockerClient != null) {
            try {
                dockerClient.close();
            } catch (IOException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
    }

    static {
        Runtime.getRuntime().addShutdownHook(new Thread(DockerManager::closeDockerClient));
    }

    public void pullImageIfNeeded(String imageName) {
        try {
            getDockerClient().inspectImageCmd(imageName).exec();
        } catch (Exception e) {
            System.out.println("Pulling image: " + imageName);
            try {
                getDockerClient().pullImageCmd(imageName)
                        .exec(new PullImageResultCallback())
                        .awaitCompletion();
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Failed to pull image: " + imageName, ex);
            }
        }
    }

    public CreateContainerResponse createContainer(String imageName, String[] cmd, String hostPath) {
        return getDockerClient().createContainerCmd(imageName)
                .withCmd(cmd)
                .withBinds(new Bind(hostPath, new Volume("/app")))
                .withMemory(100 * 1024 * 1024L)
                .withCpuShares(512)
                .exec();
    }

    public void startContainer(String containerId) {
        getDockerClient().startContainerCmd(containerId).exec();
    }

    public void removeContainer(String containerId) {
        try {
            InspectContainerResponse inspectResponse = getDockerClient().inspectContainerCmd(containerId).exec();
            if (inspectResponse.getState().getRunning()) {
                getDockerClient().stopContainerCmd(containerId).exec();
            }
            getDockerClient().removeContainerCmd(containerId).exec();
        } catch (NotFoundException e) {
            System.out.println("Container already removed or does not exist.");
        }
    }

    public String getLogs(String containerId) {
        try {
            Thread.sleep(2500);
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    StringBuilder logs = new StringBuilder();
    try (ResultCallback.Adapter<Frame> callback = new ResultCallback.Adapter<>() {
        @Override
        public void onNext(Frame frame) {
            logs.append(new String(frame.getPayload(), StandardCharsets.UTF_8));
        }
    }) {
        getDockerClient().logContainerCmd(containerId)
                .withStdOut(true)
                .withStdErr(true)
                .exec(callback)
                .awaitCompletion();
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new RuntimeException("Interrupted while reading logs", e);
    } catch (IOException e1) {
        // TODO Auto-generated catch block
        e1.printStackTrace();
    }
    return logs.toString();
}
}
