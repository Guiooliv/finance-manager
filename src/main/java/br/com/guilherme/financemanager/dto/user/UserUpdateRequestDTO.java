package br.com.guilherme.financemanager.dto.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateRequestDTO {

    private String name;

    @Email(message = "Email inválido -- Invalid email")
    private String email;

    @Size(min = 8, message = "A senha deve possuir pelo menos 8 caracteres")
    private String password;
}
