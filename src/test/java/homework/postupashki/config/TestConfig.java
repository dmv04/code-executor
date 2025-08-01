package homework.postupashki.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

import static org.mockito.Mockito.mock;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import homework.postupashki.repository.CodeExecutionResultRepository;
import homework.postupashki.repository.UserRepository;
import homework.postupashki.service.AuthService;

@TestConfiguration
@EnableJpaRepositories(
    basePackages = "homework.postupashki.repository",
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = UserRepository.class
    )
)
@EntityScan(basePackages = "homework.postupashki.model")
public class TestConfig {

    @Bean
    @Primary
    public UserRepository userRepository() {
        return mock(UserRepository.class);
    }

    @Bean
    @Primary
    public RabbitTemplate rabbitTemplate() {
        return mock(RabbitTemplate.class);
    }

    @Bean
    @Primary
    public CodeExecutionResultRepository resultRepository() {
        return mock(CodeExecutionResultRepository.class);
    }

    @Bean
    @Primary
    public AuthService authService() {
        return mock(AuthService.class);
    }
}
