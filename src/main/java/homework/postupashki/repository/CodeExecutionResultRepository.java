package homework.postupashki.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import homework.postupashki.model.CodeExecutionResult;

public interface CodeExecutionResultRepository extends JpaRepository<CodeExecutionResult, String> {
}
