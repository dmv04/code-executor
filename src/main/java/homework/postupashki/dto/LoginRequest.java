package homework.postupashki.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Schema(name = "LoginRequest")
@Getter
@Setter
public class LoginRequest {
    @Schema(example = "username", required = true)
    private String username;

    @Schema(example = "password", required = true)
    private String password;
}
