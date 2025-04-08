package homework.postupashki.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {
    
    @Bean
    public Queue codeSubmissionQueue() {
        return new Queue("code_submission_queue", true);
    }
}
