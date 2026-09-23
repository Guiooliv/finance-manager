package br.com.guilherme.financemanager.controller.expense;

import br.com.guilherme.financemanager.dto.expense.ExpenseCreateRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseResponseDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseUpdateRequestDTO;
import br.com.guilherme.financemanager.dto.filter.ExpenseFilterDTO;
import br.com.guilherme.financemanager.dto.pagination.PageResponseDTO;
import br.com.guilherme.financemanager.dto.summary.MonthlySummaryResponseDTO;
import br.com.guilherme.financemanager.service.expense.ExpenseService;
import br.com.guilherme.financemanager.service.summary.ExpenseSummaryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


@Validated
@RestController
@RequestMapping("/expenses")
@AllArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;
    private final ExpenseSummaryService expenseSummaryService;

    @PostMapping
    public ResponseEntity<ExpenseResponseDTO> create(Authentication authentication, @RequestBody @Valid final ExpenseCreateRequestDTO createRequestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(expenseService.createExpense(authentication.getName(), createRequestDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseResponseDTO> findById(@PathVariable final Long id, Authentication authentication) {
        return ResponseEntity.ok(expenseService.findById(id, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<PageResponseDTO<ExpenseResponseDTO>> findAll(
            Authentication authentication,
            @ModelAttribute ExpenseFilterDTO filter,
            @PageableDefault(
                    size = 20,
                    sort = {"date", "id"},
                    direction = Sort.Direction.DESC
            )
            Pageable pageable) {
        return ResponseEntity.ok(expenseService.findAll(authentication.getName(), filter, pageable));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ExpenseResponseDTO> update(@PathVariable final Long id, Authentication authentication, @Valid @RequestBody final ExpenseUpdateRequestDTO request){
        return ResponseEntity.ok(expenseService.updateExpense(id, authentication.getName(), request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable final Long id, Authentication authentication) {
        expenseService.deleteExpense(id, authentication.getName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/summary")
    public ResponseEntity<MonthlySummaryResponseDTO> getMonthlySummary(
            Authentication authentication,
            @RequestParam @Min(1) @Max(12) int month,
            @RequestParam int year) {

        return ResponseEntity.ok(expenseSummaryService.getMonthlySummary(authentication.getName(), year, month));
    }

}
