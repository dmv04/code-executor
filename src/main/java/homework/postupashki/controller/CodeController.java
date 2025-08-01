package homework.postupashki.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import homework.postupashki.dto.CodeRequest;
import homework.postupashki.dto.CodeTaskMessage;
import homework.postupashki.repository.CodeExecutionResultRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
public class CodeController {

    private final RabbitTemplate rabbitTemplate;

    private final CodeExecutionResultRepository resultRepository;

    @GetMapping("/check-result/{taskId}")
    public ResponseEntity<String> checkResult(@PathVariable("taskId") String taskId) {
        return resultRepository.findById(taskId)
                .map(result -> ResponseEntity.ok(result.getResult().trim()))
                .orElseGet(() -> {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Result not found");
                });
    }

    @PostMapping("/submit-code")
    public ResponseEntity<String> submitCode(@Valid @RequestBody CodeRequest codeSubmission, BindingResult result) {
        if (result.hasErrors()) {
            List<String> errors = result.getAllErrors().stream()
                    .map(DefaultMessageSourceResolvable::getDefaultMessage)
                    .toList();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Validation failed: " + String.join("; ", errors));
        }

        try {
            String taskId = UUID.randomUUID().toString();

            CodeTaskMessage message = new CodeTaskMessage(
                    taskId,
                    codeSubmission.getCode(),
                    codeSubmission.getLanguage());

            rabbitTemplate.convertAndSend("code_submission_queue", message);

            return ResponseEntity.ok(taskId);
        } catch (AmqpException ex) {
            System.out.println("Caught AmqpException: " + ex);
            // Ошибки RabbitMQ, Docker, или другие технические проблемы
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Internal server error: " + ex.getMessage());
        } catch (Exception ex) {
            // Любые другие ошибки
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unexpected error: " + ex.getMessage());
        }
    }
}
