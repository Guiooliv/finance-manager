package br.com.guilherme.financemanager.controller.expense;

import br.com.guilherme.financemanager.dto.auth.LoginRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseCreateRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseUpdateRequestDTO;
import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.enums.ExpenseCategory;
import br.com.guilherme.financemanager.enums.ExpenseStatus;
import br.com.guilherme.financemanager.repository.ExpenseRepository;
import br.com.guilherme.financemanager.repository.UserRepository;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
    void shouldListOnlyAuthenticatedUsersExpenses() throws Exception {
        mockMvc.perform(get("/expenses").header(HttpHeaders.AUTHORIZATION, authorization))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(ownExpense.getId().intValue()))
                .andExpect(jsonPath("$[0].name").value("Lunch"))
                .andExpect(jsonPath("$[0].amount").value(35.5))
                .andExpect(jsonPath("$[0].date").value("2026-09-21"))
                .andExpect(jsonPath("$[0].category").value("FOOD"))
                .andExpect(jsonPath("$[0].status").value("PENDING"));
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

    private UserEntity saveUser(String username, String passwordHash) {
        return userRepository.saveAndFlush(UserEntity.builder()
                .name(username)
                .email(username + "@example.com")
                .passwordHash(passwordHash)
                .createdAt(LocalDateTime.of(2026, 9, 21, 0, 0))
                .build());
    }

    private ExpenseEntity saveExpense(UserEntity owner, String name) {
        return expenseRepository.saveAndFlush(ExpenseEntity.builder()
                .name(name)
                .amount(new BigDecimal("35.50"))
                .date(LocalDate.of(2026, 9, 21))
                .category(ExpenseCategory.FOOD)
                .status(ExpenseStatus.PENDING)
                .user(owner)
                .build());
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
}
