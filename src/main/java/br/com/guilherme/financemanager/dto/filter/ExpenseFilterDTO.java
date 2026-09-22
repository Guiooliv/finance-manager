package br.com.guilherme.financemanager.dto.filter;

import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseFilterDTO {
    private List<ExpenseCategory> categories;

    private List<ExpenseStatus> statuses;

    private LocalDate dateFrom;

    private LocalDate dateTo;
}
