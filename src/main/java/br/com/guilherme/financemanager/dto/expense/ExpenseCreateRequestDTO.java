package br.com.guilherme.financemanager.dto.expense;

import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseCreateRequestDTO {
    @NotBlank(message = "O nome não pode ser vazio")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String name;

    @NotNull
    @Positive(message = "O valor deve ser positivo")
    @Digits(integer = 10, fraction = 2, message = "Valor inválido")
    private BigDecimal amount;

    @NotNull
    private LocalDate date;

    @NotNull
    private ExpenseCategory category;

    @NotNull
    private ExpenseStatus status;
}
