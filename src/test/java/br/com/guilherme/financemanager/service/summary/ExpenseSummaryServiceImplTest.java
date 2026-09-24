package br.com.guilherme.financemanager.service.summary;

import br.com.guilherme.financemanager.dto.summary.CategorySummaryDTO;
import br.com.guilherme.financemanager.dto.summary.MonthlySummaryResponseDTO;
import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import br.com.guilherme.financemanager.repository.ExpenseRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseSummaryServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @InjectMocks
    private ExpenseSummaryServiceImpl service;

    @Test
    void shouldSummarizeVariedExpensesByStatusAndCategory() {
        when(expenseRepository.findAll(ArgumentMatchers.<Specification<ExpenseEntity>>any()))
                .thenReturn(List.of(
                        expense("10.10", ExpenseCategory.FOOD, ExpenseStatus.PAID),
                        expense("20.20", ExpenseCategory.FOOD, ExpenseStatus.PENDING),
                        expense("5.25", ExpenseCategory.TRANSPORT, ExpenseStatus.PAID),
                        expense("7.35", ExpenseCategory.TRANSPORT, ExpenseStatus.PENDING),
                        expense("15.05", ExpenseCategory.HEALTH, ExpenseStatus.PAID)
                ));

        MonthlySummaryResponseDTO result = service.getMonthlySummary("guilherme", 2026, 9);

        assertThat(result.getYear()).isEqualTo(2026);
        assertThat(result.getMonth()).isEqualTo(9);
        assertThat(result.getTotalAmount()).isEqualByComparingTo("57.95");
        assertThat(result.getPaidAmount()).isEqualByComparingTo("30.40");
        assertThat(result.getPendingAmount()).isEqualByComparingTo("27.55");
        assertThat(result.getByCategory()).usingRecursiveComparison()
                .withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
                .ignoringCollectionOrder()
                .isEqualTo(List.of(
                        new CategorySummaryDTO(ExpenseCategory.FOOD, new BigDecimal("30.30")),
                        new CategorySummaryDTO(ExpenseCategory.TRANSPORT, new BigDecimal("12.60")),
                        new CategorySummaryDTO(ExpenseCategory.HEALTH, new BigDecimal("15.05"))
                ));
    }

    @Test
    void shouldReturnZeroTotalsAndNoCategoriesWhenMonthHasNoExpenses() {
        when(expenseRepository.findAll(ArgumentMatchers.<Specification<ExpenseEntity>>any()))
                .thenReturn(List.of());

        MonthlySummaryResponseDTO result = service.getMonthlySummary("guilherme", 2026, 9);

        assertThat(result.getYear()).isEqualTo(2026);
        assertThat(result.getMonth()).isEqualTo(9);
        assertThat(result.getTotalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getPaidAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getPendingAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(result.getByCategory()).isEmpty();
    }

    @ParameterizedTest
    @EnumSource(value = ExpenseStatus.class, names = {"PAID", "PENDING"})
    void shouldReturnZeroForStatusWithoutExpenses(ExpenseStatus status) {
        when(expenseRepository.findAll(ArgumentMatchers.<Specification<ExpenseEntity>>any()))
                .thenReturn(List.of(expense("12.34", ExpenseCategory.FOOD, status)));

        MonthlySummaryResponseDTO result = service.getMonthlySummary("guilherme", 2026, 9);

        assertThat(result.getTotalAmount()).isEqualByComparingTo("12.34");
        assertThat(result.getPaidAmount()).isEqualByComparingTo(status == ExpenseStatus.PAID ? "12.34" : "0");
        assertThat(result.getPendingAmount()).isEqualByComparingTo(status == ExpenseStatus.PENDING ? "12.34" : "0");
        assertThat(result.getByCategory()).singleElement().satisfies(category -> {
            assertThat(category.getCategory()).isEqualTo(ExpenseCategory.FOOD);
            assertThat(category.getTotalAmount()).isEqualByComparingTo("12.34");
        });
    }

    private ExpenseEntity expense(String amount, ExpenseCategory category, ExpenseStatus status) {
        return ExpenseEntity.builder()
                .amount(new BigDecimal(amount))
                .category(category)
                .status(status)
                .build();
    }
}
