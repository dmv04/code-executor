package homework.postupashki.controller;

import homework.postupashki.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
public class TaskController {
    @Autowired
    private TaskService taskService;

    @PostMapping("/task")
    public ResponseEntity<Map<String, String>> createTask() {
        String taskId = taskService.createTask();
        Map<String, String> response = new HashMap<>();
        response.put("task_id", taskId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/status/{taskId}")
    public ResponseEntity<Map<String, String>> getTaskStatus(@PathVariable("taskId") String taskId) {
        String status = taskService.getTaskStatus(taskId);
        if (status == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Map<String, String> response = new HashMap<>();
        response.put("status", status);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/result/{taskId}")
    public ResponseEntity<Map<String, String>> getTaskResult(@PathVariable("taskId") String taskId)  {
        String result = taskService.getTaskResult(taskId);
        if (result == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        Map<String, String> response = new HashMap<>();
        response.put("result", result);
        return ResponseEntity.ok(response);
    }
}