package homework.postupashki.model;

import java.time.LocalDate;

import org.springframework.data.annotation.CreatedDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CodeExecutionResult {

    @Id
    private String taskId;

    @Column(name = "result", length = 1024)
    private String result;

    @CreatedDate
    private LocalDate createdAt;

    public CodeExecutionResult() {
    }

    // Конструктор для тестов
    public CodeExecutionResult(String taskId, String result) {
        this.taskId = taskId;
        this.result = result;
        this.createdAt = LocalDate.now();
    }
}
