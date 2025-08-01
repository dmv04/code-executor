package homework.postupashki.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
@ConfigurationProperties(prefix = "homework.postupashki.docker")
@Getter
@Setter
public class DockerConfig {

    private int maxConnections;
    private int connectionTimeoutSec;
    private int responseTimeoutSec;
    private int memoryLimitMb;
    private int cpuShares;
}
