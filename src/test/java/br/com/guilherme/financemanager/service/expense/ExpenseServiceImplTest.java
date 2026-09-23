package br.com.guilherme.financemanager.service.expense;

import br.com.guilherme.financemanager.dto.expense.ExpenseCreateRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseResponseDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseUpdateRequestDTO;
import br.com.guilherme.financemanager.dto.filter.ExpenseFilterDTO;
import br.com.guilherme.financemanager.dto.pagination.PageResponseDTO;
import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import br.com.guilherme.financemanager.exception.expense.ExpenseNotFoundException;
import br.com.guilherme.financemanager.exception.usuario.UserNotFoundException;
import br.com.guilherme.financemanager.repository.ExpenseRepository;
import br.com.guilherme.financemanager.repository.UserRepository;
import br.com.guilherme.financemanager.specification.ExpenseSpecifications;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExpenseServiceImplTest {

    @Mock
    private ExpenseRepository expenseRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private Specification<ExpenseEntity> specification;

    @InjectMocks
    private ExpenseServiceImpl service;

    private UserEntity user;
    private ExpenseEntity expense;

    @BeforeEach
    void setUp() {
        user = UserEntity.builder().id(1L).name("guilherme").build();
        expense = ExpenseEntity.builder()
                .id(10L)
                .name("Lunch")
                .amount(new BigDecimal("35.50"))
                .date(LocalDate.of(2026, 9, 21))
                .category(ExpenseCategory.FOOD)
                .status(ExpenseStatus.PENDING)
                .user(user)
                .build();
    }

    @Test
    void shouldCreateExpenseForExistingUser() {
        ExpenseCreateRequestDTO request = createRequest();
        when(userRepository.findByName("guilherme")).thenReturn(Optional.of(user));
        when(expenseRepository.save(any(ExpenseEntity.class))).thenReturn(expense);

        ExpenseResponseDTO result = service.createExpense("guilherme", request);

        ArgumentCaptor<ExpenseEntity> captor = ArgumentCaptor.forClass(ExpenseEntity.class);
        verify(expenseRepository).save(captor.capture());
        ExpenseEntity submittedExpense = captor.getValue();
        assertThat(submittedExpense.getId()).isNull();
        assertThat(submittedExpense.getUser()).isSameAs(user);
        assertThat(submittedExpense).usingRecursiveComparison()
                .ignoringFields("id")
                .isEqualTo(expense);
        assertThat(result).isEqualTo(expectedResponse());
    }

    @Test
    void shouldRejectCreationWhenUserDoesNotExist() {
        ExpenseCreateRequestDTO request = createRequest();
        when(userRepository.findByName("guilherme")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.createExpense("guilherme", request))
                .isInstanceOf(UserNotFoundException.class);

        verifyNoInteractions(expenseRepository);
    }

    @Test
    void shouldFindExpenseBelongingToUser() {
        when(expenseRepository.findByIdAndUser_Name(10L, "guilherme"))
                .thenReturn(Optional.of(expense));

        ExpenseResponseDTO result = service.findById(10L, "guilherme");

        assertThat(result).isEqualTo(expectedResponse());
        verify(expenseRepository).findByIdAndUser_Name(10L, "guilherme");
    }

    @Test
    void shouldRejectFindByIdWhenExpenseDoesNotExist() {
        when(expenseRepository.findByIdAndUser_Name(10L, "guilherme"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(10L, "guilherme"))
                .isInstanceOf(ExpenseNotFoundException.class);
    }

    @Test
    void shouldRejectFindingAnotherUsersExpense() {
        String anotherUsername = "another-user";
        Long expenseId = expense.getId();

        when(expenseRepository.findByIdAndUser_Name(expenseId, anotherUsername))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(expenseId, anotherUsername))
                .isInstanceOf(ExpenseNotFoundException.class);

        verify(expenseRepository).findByIdAndUser_Name(10L, anotherUsername);
        verify(expenseRepository, never()).findById(any());
    }

    @Test
    void shouldFindAllWithoutOptionalFiltersAndReturnExpenseDTOs() {
        ExpenseFilterDTO filter = new ExpenseFilterDTO();
        Pageable pageable = PageRequest.of(1, 2, Sort.by("date").ascending());
        ExpenseEntity anotherExpense = ExpenseEntity.builder()
                .id(11L)
                .name("Bus")
                .amount(new BigDecimal("5.00"))
                .date(LocalDate.of(2026, 9, 22))
                .category(ExpenseCategory.TRANSPORT)
                .status(ExpenseStatus.PAID)
                .user(user)
                .build();

        try (MockedStatic<ExpenseSpecifications> specifications = mockStatic(ExpenseSpecifications.class)) {
            specifications.when(() -> ExpenseSpecifications.withFilter(filter, "guilherme"))
                    .thenReturn(specification);
            when(expenseRepository.findAll(specification, pageable))
                    .thenReturn(new PageImpl<>(List.of(expense, anotherExpense), pageable, 7));

            PageResponseDTO<ExpenseResponseDTO> result = service.findAll("guilherme", filter, pageable);

            assertThat(result.getContent()).containsExactly(
                    expectedResponse(),
                    new ExpenseResponseDTO(11L, "Bus", new BigDecimal("5.00"),
                            LocalDate.of(2026, 9, 22), ExpenseCategory.TRANSPORT, ExpenseStatus.PAID));
            assertThat(result.getPage()).isEqualTo(1);
            assertThat(result.getSize()).isEqualTo(2);
            assertThat(result.getTotalElements()).isEqualTo(7);
            assertThat(result.getTotalPages()).isEqualTo(4);
            assertThat(result.isFirst()).isFalse();
            assertThat(result.isLast()).isFalse();
            specifications.verify(() -> ExpenseSpecifications.withFilter(filter, "guilherme"));
            verify(expenseRepository).findAll(specification, pageable);
        }
    }

    @Test
    void shouldFindAllUsingSpecificationBuiltFromUserAndFilters() {
        Pageable pageable = PageRequest.of(0, 5);
        ExpenseFilterDTO filter = ExpenseFilterDTO.builder()
                .categories(List.of(ExpenseCategory.FOOD, ExpenseCategory.HEALTH))
                .statuses(List.of(ExpenseStatus.PENDING, ExpenseStatus.PAID))
                .dateFrom(LocalDate.of(2026, 9, 1))
                .dateTo(LocalDate.of(2026, 9, 30))
                .build();

        try (MockedStatic<ExpenseSpecifications> specifications = mockStatic(ExpenseSpecifications.class)) {
            specifications.when(() -> ExpenseSpecifications.withFilter(filter, "guilherme"))
                    .thenReturn(specification);
            when(expenseRepository.findAll(specification, pageable))
                    .thenReturn(new PageImpl<>(List.of(expense), pageable, 1));

            PageResponseDTO<ExpenseResponseDTO> result = service.findAll("guilherme", filter, pageable);

            assertThat(result.getContent()).containsExactly(expectedResponse());
            assertThat(result.getPage()).isZero();
            assertThat(result.getSize()).isEqualTo(5);
            assertThat(result.getTotalElements()).isEqualTo(1);
            assertThat(result.getTotalPages()).isEqualTo(1);
            assertThat(result.isFirst()).isTrue();
            assertThat(result.isLast()).isTrue();
            specifications.verify(() -> ExpenseSpecifications.withFilter(filter, "guilherme"));
            verify(expenseRepository).findAll(specification, pageable);
        }
    }

    @Test
    void shouldReturnEmptyPageWhenFindAllReturnsNoExpenses() {
        Pageable pageable = PageRequest.of(0, 5);
        ExpenseFilterDTO filter = ExpenseFilterDTO.builder()
                .categories(List.of(ExpenseCategory.HEALTH))
                .build();

        try (MockedStatic<ExpenseSpecifications> specifications = mockStatic(ExpenseSpecifications.class)) {
            specifications.when(() -> ExpenseSpecifications.withFilter(filter, "guilherme"))
                    .thenReturn(specification);
            when(expenseRepository.findAll(specification, pageable)).thenReturn(Page.empty(pageable));

            PageResponseDTO<ExpenseResponseDTO> result = service.findAll("guilherme", filter, pageable);

            assertThat(result.getContent()).isEmpty();
            assertThat(result.getPage()).isZero();
            assertThat(result.getSize()).isEqualTo(5);
            assertThat(result.getTotalElements()).isZero();
            assertThat(result.getTotalPages()).isZero();
            assertThat(result.isFirst()).isTrue();
            assertThat(result.isLast()).isTrue();
            specifications.verify(() -> ExpenseSpecifications.withFilter(filter, "guilherme"));
            verify(expenseRepository).findAll(specification, pageable);
        }
    }

    @Test
    void shouldUpdateProvidedFields() {
        ExpenseUpdateRequestDTO request = ExpenseUpdateRequestDTO.builder()
                .name("  Medicine  ")
                .amount(new BigDecimal("80.00"))
                .date(LocalDate.of(2026, 9, 21).plusDays(2))
                .category(ExpenseCategory.HEALTH)
                .status(ExpenseStatus.PAID)
                .build();
        when(expenseRepository.findByIdAndUser_Name(10L, "guilherme"))
                .thenReturn(Optional.of(expense));

        ExpenseResponseDTO result = service.updateExpense(10L, "guilherme", request);

        assertThat(result).isEqualTo(new ExpenseResponseDTO(10L, "Medicine",
                new BigDecimal("80.00"), LocalDate.of(2026, 9, 21).plusDays(2),
                ExpenseCategory.HEALTH, ExpenseStatus.PAID));
        assertThat(expense.getName()).isEqualTo("Medicine");
        assertThat(expense.getAmount()).isEqualByComparingTo("80.00");
        assertThat(expense.getDate()).isEqualTo(LocalDate.of(2026, 9, 21).plusDays(2));
        assertThat(expense.getCategory()).isEqualTo(ExpenseCategory.HEALTH);
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.PAID);
        assertThat(expense.getUser()).isSameAs(user);
    }

    @Test
    void shouldPreserveFieldsNotProvidedInUpdate() {
        ExpenseUpdateRequestDTO request = ExpenseUpdateRequestDTO.builder()
                .status(ExpenseStatus.PAID)
                .build();
        when(expenseRepository.findByIdAndUser_Name(10L, "guilherme"))
                .thenReturn(Optional.of(expense));

        ExpenseResponseDTO result = service.updateExpense(10L, "guilherme", request);

        assertThat(result).isEqualTo(new ExpenseResponseDTO(10L, "Lunch",
                new BigDecimal("35.50"), LocalDate.of(2026, 9, 21),
                ExpenseCategory.FOOD, ExpenseStatus.PAID));
        assertThat(expense.getName()).isEqualTo("Lunch");
        assertThat(expense.getAmount()).isEqualByComparingTo("35.50");
        assertThat(expense.getDate()).isEqualTo(LocalDate.of(2026, 9, 21));
        assertThat(expense.getCategory()).isEqualTo(ExpenseCategory.FOOD);
        assertThat(expense.getStatus()).isEqualTo(ExpenseStatus.PAID);
        assertThat(expense.getUser()).isSameAs(user);
    }

    @Test
    void shouldRejectUpdateWhenExpenseDoesNotExist() {
        ExpenseUpdateRequestDTO request = ExpenseUpdateRequestDTO.builder()
                .name("Updated expense")
                .build();
        when(expenseRepository.findByIdAndUser_Name(10L, "guilherme"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateExpense(10L, "guilherme", request))
                .isInstanceOf(ExpenseNotFoundException.class);

        verify(expenseRepository, never()).save(any(ExpenseEntity.class));
    }

    @Test
    void shouldDeleteExpenseBelongingToUser() {
        when(expenseRepository.findByIdAndUser_Name(10L, "guilherme"))
                .thenReturn(Optional.of(expense));

        service.deleteExpense(10L, "guilherme");

        verify(expenseRepository).delete(expense);
    }

    @Test
    void shouldRejectDeletionWhenExpenseDoesNotExist() {
        when(expenseRepository.findByIdAndUser_Name(10L, "guilherme"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteExpense(10L, "guilherme"))
                .isInstanceOf(ExpenseNotFoundException.class);

        verify(expenseRepository, never()).delete(any(ExpenseEntity.class));
    }

    private ExpenseCreateRequestDTO createRequest() {
        return new ExpenseCreateRequestDTO("Lunch", new BigDecimal("35.50"),
                LocalDate.of(2026, 9, 21),
                ExpenseCategory.FOOD, ExpenseStatus.PENDING);
    }

    private ExpenseResponseDTO expectedResponse() {
        return new ExpenseResponseDTO(10L, "Lunch", new BigDecimal("35.50"),
                LocalDate.of(2026, 9, 21),
                ExpenseCategory.FOOD, ExpenseStatus.PENDING);
    }
}
