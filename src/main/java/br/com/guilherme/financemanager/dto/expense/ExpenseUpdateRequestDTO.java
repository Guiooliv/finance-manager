package br.com.guilherme.financemanager.dto.expense;

import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import jakarta.validation.constraints.Positive;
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
    private String name;

    @Positive
    private BigDecimal amount;

    private LocalDate date;

    private ExpenseCategory category;

    private ExpenseStatus status;
}
