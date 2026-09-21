package br.com.guilherme.financemanager.service.expense;

import br.com.guilherme.financemanager.dto.expense.ExpenseCreateRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseResponseDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseUpdateRequestDTO;

import java.util.List;

public interface ExpenseService {
    ExpenseResponseDTO createExpense(String username, ExpenseCreateRequestDTO request);

    List<ExpenseResponseDTO> findAll(String username);

    ExpenseResponseDTO findById(Long expenseId, String username);

    ExpenseResponseDTO updateExpense(Long expenseId, String username, ExpenseUpdateRequestDTO request);

    void deleteExpense(Long expenseId, String username);
}
