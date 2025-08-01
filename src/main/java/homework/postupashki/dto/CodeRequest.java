package homework.postupashki.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CodeRequest {

    @NotBlank(message = "Code must not be blank")
    private String code;

    @NotBlank(message = "Language must not be blank")
    private String language;

}
