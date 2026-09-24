package br.com.guilherme.financemanager.dto.summary;

import br.com.guilherme.financemanager.enums.ExpenseCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CategorySummaryDTO {
    private ExpenseCategory category;
    private BigDecimal totalAmount;
}
