package br.com.guilherme.financemanager.dto.expense;

import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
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
public class ExpenseUpdateRequestDTO {
    @Pattern(regexp = "\\s*\\S[\\s\\S]*", message = "O nome não pode ser vazio ou conter apenas espaços")
    @Size(max = 100, message = "O nome deve ter no máximo 100 caracteres")
    private String name;

    @Positive(message = "O valor deve ser positivo")
    @Digits(integer = 10, fraction = 2, message = "Valor inválido")
    private BigDecimal amount;

    private LocalDate date;

    private ExpenseCategory category;

    private ExpenseStatus status;
}
