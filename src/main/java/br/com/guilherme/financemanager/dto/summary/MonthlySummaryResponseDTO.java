package br.com.guilherme.financemanager.dto.summary;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonthlySummaryResponseDTO {
    private Integer year;
    private Integer month;
    private BigDecimal totalAmount;
    private BigDecimal paidAmount;
    private BigDecimal pendingAmount;
    private List<CategorySummaryDTO> byCategory;

    public static MonthlySummaryResponseDTO from(List<CategorySummaryDTO> categorySummaryDTO) {
        return MonthlySummaryResponseDTO.builder()
                .year()
                .month()
                .totalAmount()
                .paidAmount()
                .byCategory()
                .build();
    }
}
