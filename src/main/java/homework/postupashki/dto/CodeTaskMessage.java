package homework.postupashki.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeTaskMessage {

    private String taskId;

    private String code;

    private String language;

}
