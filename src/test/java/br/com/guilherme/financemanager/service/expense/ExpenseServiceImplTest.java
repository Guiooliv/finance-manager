package br.com.guilherme.financemanager.service.expense;

import br.com.guilherme.financemanager.dto.expense.ExpenseCreateRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseResponseDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseUpdateRequestDTO;
import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import br.com.guilherme.financemanager.exception.expense.ExpenseNotFoundException;
import br.com.guilherme.financemanager.exception.usuario.UserNotFoundException;
import br.com.guilherme.financemanager.repository.ExpenseRepository;
import br.com.guilherme.financemanager.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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
    void shouldReturnUserExpenses() {
        ExpenseEntity anotherExpense = ExpenseEntity.builder()
                .id(11L)
                .name("Bus")
                .amount(new BigDecimal("5.00"))
                .date(LocalDate.of(2026, 9, 21).plusDays(1))
                .category(ExpenseCategory.TRANSPORT)
                .status(ExpenseStatus.PAID)
                .user(user)
                .build();
        when(expenseRepository.findAllByUser_Name("guilherme")).thenReturn(List.of(expense, anotherExpense));

        List<ExpenseResponseDTO> result = service.findAll("guilherme");

        assertThat(result).containsExactlyInAnyOrder(
                expectedResponse(),
                new ExpenseResponseDTO(11L, "Bus", new BigDecimal("5.00"),
                        LocalDate.of(2026, 9, 21).plusDays(1),
                        ExpenseCategory.TRANSPORT, ExpenseStatus.PAID));
        verify(expenseRepository).findAllByUser_Name("guilherme");
    }

    @Test
    void shouldReturnEmptyListWhenUserHasNoExpenses() {
        when(expenseRepository.findAllByUser_Name("guilherme")).thenReturn(List.of());

        assertThat(service.findAll("guilherme")).isEmpty();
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
