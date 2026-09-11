package br.com.guilherme.financemanager.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {
    @NotBlank(message = "Nome é obrigatorio -- Name is required")
    @Size(max = 100, message = "Nome muito longo -- Name is too long")
    private String username;

    @NotBlank(message = "Senha é obrigatória -- Password is required")
    @Size(min = 8, message = "A senha deve possuir pelo menos 8 caracteres -- Password must contain at least 8 characters")
    private String password;
}
