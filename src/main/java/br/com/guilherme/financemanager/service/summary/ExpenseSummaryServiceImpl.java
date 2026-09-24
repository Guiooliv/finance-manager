package br.com.guilherme.financemanager.service.summary;

import br.com.guilherme.financemanager.dto.filter.ExpenseFilterDTO;
import br.com.guilherme.financemanager.dto.summary.CategorySummaryDTO;
import br.com.guilherme.financemanager.dto.summary.MonthlySummaryResponseDTO;
import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import br.com.guilherme.financemanager.repository.ExpenseRepository;
import br.com.guilherme.financemanager.specification.ExpenseSpecifications;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Slf4j
public class ExpenseSummaryServiceImpl implements ExpenseSummaryService {

    private final ExpenseRepository expenseRepository;

    @Override
    public MonthlySummaryResponseDTO getMonthlySummary(String username, int year, int month) {
        log.info("Gerando resumo mensal - username={}, year={}, month={}", username, year, month);

        YearMonth yearMonth = YearMonth.of(year, month);

        LocalDate dateFrom = yearMonth.atDay(1);
        LocalDate dateTo = yearMonth.atEndOfMonth();

        ExpenseFilterDTO filter = ExpenseFilterDTO.builder()
                .dateFrom(dateFrom)
                .dateTo(dateTo)
                .build();

        Specification<ExpenseEntity> specification = ExpenseSpecifications.withFilter(filter, username);

        List<ExpenseEntity> expenses = expenseRepository.findAll(specification);

        if (expenses.isEmpty()) {
            log.warn("Nenhuma despesa encontrada para username={} no período {} a {}", username, dateFrom, dateTo);
        } else {
            log.debug("{} despesas encontradas para username={} no período {} a {}", expenses.size(), username, dateFrom, dateTo);
        }

        BigDecimal totalAmount = expenses.stream().map(ExpenseEntity::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal paidAmount = expenses.stream().filter(expense -> expense.getStatus() == ExpenseStatus.PAID)
                .map(ExpenseEntity::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pendingAmount = expenses.stream().filter(expense -> expense.getStatus() == ExpenseStatus.PENDING)
                .map(ExpenseEntity::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<ExpenseCategory, BigDecimal> totalByCategory = expenses.stream()
                .collect(Collectors.groupingBy(
                        ExpenseEntity::getCategory,
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                ExpenseEntity::getAmount,
                                BigDecimal::add
                        )
                ));

        List<CategorySummaryDTO> categorySummaries = totalByCategory.entrySet().stream()
                .map(entry -> CategorySummaryDTO.builder()
                        .category(entry.getKey())
                        .totalAmount(entry.getValue())
                        .build())
                .sorted(Comparator.comparing(CategorySummaryDTO::getTotalAmount).reversed())
                .toList();

        log.info("Resumo mensal gerado - username={}, year={}, month={}, total={}, pago={}, pendente={}",
                username, year, month, totalAmount, paidAmount, pendingAmount);

        return MonthlySummaryResponseDTO.builder()
                .year(year)
                .month(month)
                .totalAmount(totalAmount)
                .paidAmount(paidAmount)
                .pendingAmount(pendingAmount)
                .byCategory(categorySummaries)
                .build();
    }
}
