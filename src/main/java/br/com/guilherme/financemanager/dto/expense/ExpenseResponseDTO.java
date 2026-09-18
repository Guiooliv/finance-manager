package br.com.guilherme.financemanager.dto.expense;

import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseResponseDTO {
    private Long id;
    private String name;
    private BigDecimal amount;
    private LocalDate date;
    private ExpenseCategory category;
    private ExpenseStatus status;

    public static ExpenseResponseDTO from(@NonNull ExpenseEntity entity) {
        return ExpenseResponseDTO.builder()
                .id(entity.getId())
                .name(entity.getName())
                .amount(entity.getAmount())
                .date(entity.getDate())
                .category(entity.getCategory())
                .status(entity.getStatus())
                .build();
    }

    public static List<ExpenseResponseDTO> from(@NonNull List<ExpenseEntity> entities) {
        return entities.stream()
                .map(ExpenseResponseDTO::from)
                .toList();
    }
}
