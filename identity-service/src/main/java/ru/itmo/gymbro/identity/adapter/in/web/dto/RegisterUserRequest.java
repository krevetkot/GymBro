package ru.itmo.gymbro.identity.adapter.in.web.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import ru.itmo.gymbro.identity.domain.Role;

@Schema(example = "{\"email\":\"alex@example.com\",\"password\":\"Training123!\",\"role\":\"USER\"}")
@Getter
public class RegisterUserRequest {

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotBlank
    @Size(min = 8, max = 72)
    private String password;

    @Schema(description = "Роль нового пользователя: USER или ADMIN; по умолчанию USER")
    private Role role;
}
