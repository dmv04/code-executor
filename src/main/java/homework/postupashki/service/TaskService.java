package homework.postupashki.service;

import homework.postupashki.model.Task;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class TaskService {
    private final Map<String, Task> tasks = new HashMap<>();

    public String createTask() {
        Task task = new Task();
        tasks.put(task.getTaskId(), task);
        simulateTaskProcessing(task);
        return task.getTaskId();
    }

    public String getTaskStatus(String taskId) {
        Task task = tasks.get(taskId);
        return task != null ? task.getStatus() : null;
    }

    public String getTaskResult(String taskId) {
        Task task = tasks.get(taskId);
        return task != null ? task.getResult() : null;
    }

    private void simulateTaskProcessing(Task task) {
        new Thread(() -> {
            try {
                Thread.sleep(5000); // Имитация обработки задачи
                task.setStatus("ready");
                task.setResult("Task completed successfully");
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}