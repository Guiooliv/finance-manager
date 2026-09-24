package br.com.guilherme.financemanager.controller.expense;

import br.com.guilherme.financemanager.dto.auth.LoginRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseCreateRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseUpdateRequestDTO;
import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import br.com.guilherme.financemanager.exception.expense.InvalidExpenseDateRangeException;
import br.com.guilherme.financemanager.repository.ExpenseRepository;
import br.com.guilherme.financemanager.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExpenseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EntityManager entityManager;

    private UserEntity user;
    private ExpenseEntity ownExpense;
    private ExpenseEntity anotherUsersExpense;
    private String authorization;

    private ExpenseEntity saveExpense(UserEntity owner, String name) {
        return saveExpense(owner, name, ExpenseCategory.FOOD, ExpenseStatus.PENDING,
                LocalDate.of(2026, 9, 21));
    }

    private ExpenseEntity saveExpense(UserEntity owner, String name, ExpenseCategory category,
                                      ExpenseStatus status, LocalDate date) {
        return expenseRepository.saveAndFlush(ExpenseEntity.builder()
                .name(name)
                .amount(new BigDecimal("35.50"))
                .date(date)
                .category(category)
                .status(status)
                .user(owner)
                .build());
    }

    private void saveExpensesForFiltering() {
        ownExpense.setDate(LocalDate.of(2026, 9, 1));

        saveExpense(user, "Netflix", ExpenseCategory.SUBSCRIPTION, ExpenseStatus.PAID,
                LocalDate.of(2026, 9, 30));

        saveExpense(user, "Medicine", ExpenseCategory.HEALTH, ExpenseStatus.PAID,
                LocalDate.of(2026, 10, 1));

        saveExpense(anotherUsersExpense.getUser(), "Private paid expense",
                ExpenseCategory.SUBSCRIPTION, ExpenseStatus.PAID, LocalDate.of(2026, 9, 30));
    }

    private ExpenseCreateRequestDTO createRequest() {
        return new ExpenseCreateRequestDTO("Bus", new BigDecimal("5.25"), LocalDate.of(2026, 9, 21),
                ExpenseCategory.TRANSPORT, ExpenseStatus.PAID);
    }

    private ExpenseEntity reloadExpense(Long id) {
        flushAndClear();
        return expenseRepository.findById(id).orElseThrow();
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @BeforeEach
    void setUp() throws Exception {
        String passwordHash = passwordEncoder.encode("password123");

        user = saveUser("guilherme", passwordHash);

        UserEntity anotherUser = saveUser("another-user", passwordHash);

        ownExpense = saveExpense(user, "Lunch");

        anotherUsersExpense = saveExpense(anotherUser, "Private expense");

        String response = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(new LoginRequestDTO("guilherme", "password123"))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        String token = jsonMapper.readTree(response).get("token").asString();

        assertThat(token).isNotBlank();

        authorization = "Bearer " + token;
    }

    @Test
    void shouldCreateExpenseWithValidToken() throws Exception {
        ExpenseCreateRequestDTO request = createRequest();
        long initialCount = expenseRepository.count();

        String response = mockMvc.perform(post("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Bus"))
                .andExpect(jsonPath("$.amount").value(5.25))
                .andExpect(jsonPath("$.date").value("2026-09-21"))
                .andExpect(jsonPath("$.category").value("TRANSPORT"))
                .andExpect(jsonPath("$.status").value("PAID"))
                .andReturn().getResponse().getContentAsString();

        Long createdId = jsonMapper.readTree(response).get("id").longValue();
        ExpenseEntity createdExpense = reloadExpense(createdId);
        assertThat(expenseRepository.count()).isEqualTo(initialCount + 1);
        assertThat(createdExpense.getUser().getId()).isEqualTo(user.getId());
        assertThat(createdExpense.getName()).isEqualTo("Bus");
        assertThat(createdExpense.getAmount()).isEqualByComparingTo("5.25");
        assertThat(createdExpense.getDate()).isEqualTo(LocalDate.of(2026, 9, 21));
        assertThat(createdExpense.getCategory()).isEqualTo(ExpenseCategory.TRANSPORT);
        assertThat(createdExpense.getStatus()).isEqualTo(ExpenseStatus.PAID);
    }

    @Test
    void shouldRejectInvalidCreateRequest() throws Exception {
        ExpenseCreateRequestDTO request = createRequest();
        request.setAmount(BigDecimal.ZERO);
        long initialCount = expenseRepository.count();

        mockMvc.perform(post("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        flushAndClear();
        assertThat(expenseRepository.count()).isEqualTo(initialCount);
    }

    @Test
    void shouldRejectCreationWithoutToken() throws Exception {
        long initialCount = expenseRepository.count();

        mockMvc.perform(post("/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(createRequest())))
                .andExpect(status().isUnauthorized());

        flushAndClear();
        assertThat(expenseRepository.count()).isEqualTo(initialCount);
    }

    @Test
    void shouldApplyPageableDefaultsWhenPaginationParametersAreOmitted() throws Exception {
        saveExpense(user, "Newer expense", ExpenseCategory.FOOD, ExpenseStatus.PENDING,
                LocalDate.of(2026, 9, 22));
        saveExpense(user, "Dinner");
        saveExpense(user, "Older expense", ExpenseCategory.FOOD, ExpenseStatus.PENDING,
                LocalDate.of(2026, 9, 20));
        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name",
                        contains("Newer expense", "Dinner", "Lunch", "Older expense")))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(4))
                .andExpect(jsonPath("$.totalPages").value(1))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void shouldLimitRequestedPageSizeToConfiguredMaximum() throws Exception {
        // Together with ownExpense, this creates 101 expenses for the authenticated user.
        for (int index = 0; index < 100; index++) {
            saveExpense(user, "Expense " + index);
        }
        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("page", "0")
                        .param("size", "101")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(100))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(100))
                .andExpect(jsonPath("$.totalElements").value(101))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(true))
                .andExpect(jsonPath("$.last").value(false));
    }

    @ParameterizedTest
    @MethodSource("paginationRequests")
    void shouldPaginateOnlyAuthenticatedUsersExpenses(int page, int size, List<String> expectedNames,
                                                     int totalPages, boolean first, boolean last) throws Exception {
        // Interleave owners so that filtering after pagination would produce incorrect pages.
        saveExpense(user, "Dinner");
        saveExpense(anotherUsersExpense.getUser(), "Another private expense");
        saveExpense(user, "Snack");
        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("page", Integer.toString(page))
                        .param("size", Integer.toString(size))
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", contains(expectedNames.toArray(String[]::new))))
                .andExpect(jsonPath("$.page").value(page))
                .andExpect(jsonPath("$.size").value(size))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(totalPages))
                .andExpect(jsonPath("$.first").value(first))
                .andExpect(jsonPath("$.last").value(last));
    }

    private static Stream<Arguments> paginationRequests() {
        return Stream.of(
                Arguments.of(0, 1, List.of("Lunch"), 3, true, false),
                Arguments.of(1, 1, List.of("Dinner"), 3, false, false),
                Arguments.of(0, 2, List.of("Lunch", "Dinner"), 2, true, false),
                Arguments.of(1, 2, List.of("Snack"), 2, false, true)
        );
    }

    @ParameterizedTest
    @CsvSource({"0, Netflix, true, false", "1, Medicine, false, true"})
    void shouldApplyFilterBeforePagination(int page, String expectedName, boolean first, boolean last) throws Exception {
        saveExpensesForFiltering();
        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("statuses", "PAID")
                        .param("page", Integer.toString(page))
                        .param("size", "1")
                        .param("sort", "id,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", contains(expectedName)))
                .andExpect(jsonPath("$.content[*].status", contains("PAID")))
                .andExpect(jsonPath("$.page").value(page))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.first").value(first))
                .andExpect(jsonPath("$.last").value(last));
    }

    @Test
    void shouldFindAllByCategory() throws Exception {
        saveExpensesForFiltering();
        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("categories", "FOOD"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", containsInAnyOrder("Lunch")));
    }

    @Test
    void shouldFindAllByMultipleCategories() throws Exception {
        saveExpensesForFiltering();
        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("categories", "FOOD", "HEALTH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", containsInAnyOrder("Lunch", "Medicine")));
    }

    @Test
    void shouldFindAllByStatus() throws Exception {
        saveExpensesForFiltering();
        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("statuses", "PAID"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", containsInAnyOrder("Netflix", "Medicine")));
    }

    @Test
    void shouldFindAllByInclusiveDateRange() throws Exception {
        saveExpensesForFiltering();

        saveExpense(user, "August expense", ExpenseCategory.OTHER, ExpenseStatus.PENDING, LocalDate.of(2026, 8, 31));

        saveExpense(user, "First day",
                ExpenseCategory.FOOD,
                ExpenseStatus.PENDING,
                LocalDate.of(2026, 9, 1));

        saveExpense(user, "Last day",
                ExpenseCategory.OTHER,
                ExpenseStatus.PAID,
                LocalDate.of(2026, 9, 30));

        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("dateFrom", "2026-09-01")
                        .param("dateTo", "2026-09-30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", containsInAnyOrder("Lunch","Netflix","First day", "Last day")));
    }

    @Test
    void shouldRejectFindAllWithInvalidDateRange() throws Exception {
        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("dateFrom", "2026-09-30")
                        .param("dateTo", "2026-09-01"))
                .andExpect(status().isBadRequest())
                .andExpect(result -> assertThat(result.getResolvedException())
                        .isInstanceOf(InvalidExpenseDateRangeException.class))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.path").value("/expenses"));
    }

    @Test
    void shouldReturnOnlyAuthenticatedUsersExpensesWhenFiltering() throws Exception {
        saveExpensesForFiltering();

        saveExpense(
                anotherUsersExpense.getUser(),
                "Another user's food",
                ExpenseCategory.FOOD,
                ExpenseStatus.PENDING,
                LocalDate.of(2026, 9, 21)
        );

        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("categories", "FOOD")
                        .param("statuses", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", containsInAnyOrder("Lunch")));

    }

    @Test
    void shouldFindAllByCategoryAndStatus() throws Exception {
        saveExpensesForFiltering();
        saveExpense(user, "Dinner", ExpenseCategory.FOOD, ExpenseStatus.PAID,
                LocalDate.of(2026, 9, 21));
        saveExpense(user, "Bus", ExpenseCategory.TRANSPORT, ExpenseStatus.PENDING,
                LocalDate.of(2026, 9, 21));
        flushAndClear();

        mockMvc.perform(get("/expenses")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("categories", "FOOD")
                        .param("statuses", "PENDING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[*].name", containsInAnyOrder("Lunch")));
    }

    @Test
    void shouldFindOwnExpense() throws Exception {
        mockMvc.perform(get("/expenses/{id}", ownExpense.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ownExpense.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Lunch"))
                .andExpect(jsonPath("$.amount").value(35.5))
                .andExpect(jsonPath("$.date").value("2026-09-21"))
                .andExpect(jsonPath("$.category").value("FOOD"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void shouldReturnNotFoundForAnotherUsersExpense() throws Exception {
        mockMvc.perform(get("/expenses/{id}", anotherUsersExpense.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.path").value("/expenses/" + anotherUsersExpense.getId()));
    }

    @Test
    void shouldUpdateOwnExpense() throws Exception {
        ExpenseUpdateRequestDTO request = ExpenseUpdateRequestDTO.builder()
                .name("Dinner")
                .amount(new BigDecimal("42.75"))
                .build();

        mockMvc.perform(patch("/expenses/{id}", ownExpense.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(ownExpense.getId().intValue()))
                .andExpect(jsonPath("$.name").value("Dinner"))
                .andExpect(jsonPath("$.amount").value(42.75))
                .andExpect(jsonPath("$.date").value("2026-09-21"))
                .andExpect(jsonPath("$.category").value("FOOD"))
                .andExpect(jsonPath("$.status").value("PENDING"));

        ExpenseEntity updatedExpense = reloadExpense(ownExpense.getId());
        assertThat(updatedExpense.getName()).isEqualTo("Dinner");
        assertThat(updatedExpense.getAmount()).isEqualByComparingTo("42.75");
        assertThat(updatedExpense.getDate()).isEqualTo(LocalDate.of(2026, 9, 21));
        assertThat(updatedExpense.getCategory()).isEqualTo(ExpenseCategory.FOOD);
        assertThat(updatedExpense.getStatus()).isEqualTo(ExpenseStatus.PENDING);
        assertThat(updatedExpense.getUser().getId()).isEqualTo(user.getId());
    }

    @Test
    void shouldRejectUpdateWithBlankName() throws Exception {
        ExpenseUpdateRequestDTO request = ExpenseUpdateRequestDTO.builder().name("   ").build();

        mockMvc.perform(patch("/expenses/{id}", ownExpense.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        assertThat(reloadExpense(ownExpense.getId()).getName()).isEqualTo("Lunch");
    }

    @Test
    void shouldRejectUpdatingAnotherUsersExpense() throws Exception {
        ExpenseUpdateRequestDTO request = ExpenseUpdateRequestDTO.builder().name("Changed name").build();

        mockMvc.perform(patch("/expenses/{id}", anotherUsersExpense.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());

        assertThat(reloadExpense(anotherUsersExpense.getId()).getName()).isEqualTo("Private expense");
        assertThat(expenseRepository.findById(ownExpense.getId()).orElseThrow().getName()).isEqualTo("Lunch");
    }

    @Test
    void shouldDeleteOwnExpense() throws Exception {
        mockMvc.perform(delete("/expenses/{id}", ownExpense.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        flushAndClear();
        assertThat(expenseRepository.existsById(ownExpense.getId())).isFalse();
        assertThat(expenseRepository.existsById(anotherUsersExpense.getId())).isTrue();
    }

    @Test
    void shouldRejectDeletingAnotherUsersExpense() throws Exception {
        mockMvc.perform(delete("/expenses/{id}", anotherUsersExpense.getId())
                        .header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isNotFound());

        flushAndClear();
        assertThat(expenseRepository.existsById(anotherUsersExpense.getId())).isTrue();
        assertThat(expenseRepository.existsById(ownExpense.getId())).isTrue();
    }

    @ParameterizedTest
    @CsvSource({"2026, 9, 30", "2024, 2, 29", "2026, 12, 31"})
    void shouldSummarizeOnlyRequestedMonthIncludingFirstAndLastDay(int year, int month, int lastDay) throws Exception {
        LocalDate firstDate = LocalDate.of(year, month, 1);
        LocalDate lastDate = LocalDate.of(year, month, lastDay);
        ownExpense.setDate(firstDate);
        ownExpense.setAmount(new BigDecimal("10.10"));
        ownExpense.setStatus(ExpenseStatus.PAID);
        ExpenseEntity lastDayExpense = saveExpense(user, "Last day", ExpenseCategory.TRANSPORT,
                ExpenseStatus.PENDING, lastDate);
        lastDayExpense.setAmount(new BigDecimal("20.20"));
        saveExpense(user, "Previous month", ExpenseCategory.OTHER, ExpenseStatus.PAID, firstDate.minusDays(1));
        saveExpense(user, "Next month", ExpenseCategory.OTHER, ExpenseStatus.PENDING, lastDate.plusDays(1));
        saveExpense(user, "Same month in another year", ExpenseCategory.OTHER, ExpenseStatus.PAID,
                firstDate.minusYears(1));
        flushAndClear();

        mockMvc.perform(get("/expenses/summary")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("year", Integer.toString(year))
                        .param("month", Integer.toString(month)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year").value(year))
                .andExpect(jsonPath("$.month").value(month))
                .andExpect(jsonPath("$.totalAmount").value(30.3))
                .andExpect(jsonPath("$.paidAmount").value(10.1))
                .andExpect(jsonPath("$.pendingAmount").value(20.2))
                .andExpect(jsonPath("$.byCategory[*].category", containsInAnyOrder("FOOD", "TRANSPORT")))
                .andExpect(jsonPath("$.byCategory[?(@.category == 'FOOD')].totalAmount", contains(10.1)))
                .andExpect(jsonPath("$.byCategory[?(@.category == 'TRANSPORT')].totalAmount", contains(20.2)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 13})
    void shouldRejectMonthlySummaryWithInvalidMonth(int month) throws Exception {
        mockMvc.perform(get("/expenses/summary")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("year", "2026")
                        .param("month", Integer.toString(month)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldExcludeAnotherUsersExpensesFromMonthlySummary() throws Exception {
        anotherUsersExpense.setAmount(new BigDecimal("999.99"));
        anotherUsersExpense.setCategory(ExpenseCategory.HEALTH);
        anotherUsersExpense.setStatus(ExpenseStatus.PAID);
        flushAndClear();

        mockMvc.perform(get("/expenses/summary")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("year", "2026")
                        .param("month", "9"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalAmount").value(35.5))
                .andExpect(jsonPath("$.paidAmount").value(0))
                .andExpect(jsonPath("$.pendingAmount").value(35.5))
                .andExpect(jsonPath("$.byCategory[*].category", contains("FOOD")))
                .andExpect(jsonPath("$.byCategory[0].totalAmount").value(35.5));
    }

    @Test
    void shouldRejectMonthlySummaryWithoutAuthentication() throws Exception {
        mockMvc.perform(get("/expenses/summary")
                        .param("year", "2026")
                        .param("month", "9"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnEmptyMonthlySummaryForValidMonthWithoutExpenses() throws Exception {
        mockMvc.perform(get("/expenses/summary")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param("year", "2026")
                        .param("month", "8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.year").value(2026))
                .andExpect(jsonPath("$.month").value(8))
                .andExpect(jsonPath("$.totalAmount").value(0))
                .andExpect(jsonPath("$.paidAmount").value(0))
                .andExpect(jsonPath("$.pendingAmount").value(0))
                .andExpect(jsonPath("$.byCategory").isArray())
                .andExpect(jsonPath("$.byCategory").isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"year, 2026", "month, 9"})
    void shouldRejectMonthlySummaryWhenRequiredParameterIsMissing(String providedParameter, String value) throws Exception {
        mockMvc.perform(get("/expenses/summary")
                        .header(HttpHeaders.AUTHORIZATION, authorization)
                        .param(providedParameter, value))
                .andExpect(status().isBadRequest());
    }

    private UserEntity saveUser(String username, String passwordHash) {
        return userRepository.saveAndFlush(UserEntity.builder()
                .name(username)
                .email(username + "@example.com")
                .passwordHash(passwordHash)
                .createdAt(LocalDateTime.of(2026, 9, 21, 0, 0))
                .build());
    }
}
