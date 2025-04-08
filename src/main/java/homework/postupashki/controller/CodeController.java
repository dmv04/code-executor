package homework.postupashki.controller;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import homework.postupashki.dto.CodeRequest;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
public class CodeController {

    private final RabbitTemplate rabbitTemplate;

    public CodeController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/submit-code")
    public void submitCode(@RequestBody CodeRequest codeSubmission) {
        String message = "{\"code\": \"" + codeSubmission.getCode() + "\", \"language\": \"" + codeSubmission.getLanguage() + "\"}";
        rabbitTemplate.convertAndSend("code_submission_queue", message);
    }
}
