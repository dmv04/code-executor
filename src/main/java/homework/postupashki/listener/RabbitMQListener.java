package homework.postupashki.listener;

import org.json.JSONObject;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import homework.postupashki.handler.CodeExecutionHandler;
import homework.postupashki.service.CodeExecutor;

@Service
public class RabbitMQListener {
    @Autowired
    private final CodeExecutionHandler codeExecutionHandler;

    @Autowired
    private CodeExecutor codeExecutor;

    public RabbitMQListener(CodeExecutionHandler codeExecutionHandler) {
        this.codeExecutionHandler = codeExecutionHandler;
    }

    @RabbitListener(queues = "code_submission_queue")
    public void listen(String message) {
        try {
            JSONObject json = new JSONObject(message);
            String code = json.getString("code");
            String language = json.getString("language");

            String result = codeExecutor.executeCode(code, language);
            codeExecutionHandler.broadcastResult(result);

        } catch (Exception e) {
            codeExecutionHandler.broadcastResult("Error: " + e.getMessage());
        }
    }
}