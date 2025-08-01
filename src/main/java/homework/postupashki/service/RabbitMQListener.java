package homework.postupashki.service;

import java.io.IOException;
import java.time.LocalDate;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import homework.postupashki.dto.CodeTaskMessage;
import homework.postupashki.model.CodeExecutionResult;
import homework.postupashki.repository.CodeExecutionResultRepository;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RabbitMQListener {

    private final CodeExecutor codeExecutor;
    private final CodeExecutionResultRepository resultRepository;

    @RabbitListener(queues = "code_submission_queue")
    public void processCode(CodeTaskMessage message) throws IOException {
        String result = codeExecutor.executeCode(message.getCode(), message.getLanguage(), message.getTaskId());

        CodeExecutionResult executionResult = new CodeExecutionResult();
        executionResult.setTaskId(message.getTaskId());
        executionResult.setResult(result);
        executionResult.setCreatedAt(LocalDate.now());

        resultRepository.save(executionResult);
    }
}
