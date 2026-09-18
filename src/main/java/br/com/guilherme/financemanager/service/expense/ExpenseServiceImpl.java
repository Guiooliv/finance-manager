package br.com.guilherme.financemanager.service.expense;

import br.com.guilherme.financemanager.dto.expense.ExpenseCreateRequestDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseResponseDTO;
import br.com.guilherme.financemanager.dto.expense.ExpenseUpdateRequestDTO;
import br.com.guilherme.financemanager.entity.ExpenseEntity;
import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.exception.expense.ExpenseNotFoundException;
import br.com.guilherme.financemanager.exception.usuario.UserNotFoundException;
import br.com.guilherme.financemanager.repository.ExpenseRepository;
import br.com.guilherme.financemanager.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@AllArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public ExpenseResponseDTO createExpense(String username, ExpenseCreateRequestDTO request) {
        log.debug("Buscando usuário por NOME: {} -- Finding user by NAME: {}", username, username);

        UserEntity user = userRepository.findByName(username)
                .orElseThrow(UserNotFoundException::new);

        ExpenseEntity expenseEntity = ExpenseEntity.builder()
                .name(request.getName())
                .amount(request.getAmount())
                .date(request.getDate())
                .category(request.getCategory())
                .status(request.getStatus())
                .user(user)
                .build();

        log.debug("Criando despesas para o usuário: {} -- Creating expenses for the user: {}", username, username);
        ExpenseEntity savedExpense = expenseRepository.save(expenseEntity);

        return ExpenseResponseDTO.from(savedExpense);
    }

    @Override
    public ExpenseResponseDTO findById(Long expenseId, String username) {
        log.debug("Buscando despesa pelo id: {} e usuario: {} -- Finding expenses for the id: {} and user: {} ",
                expenseId, username, expenseId, username);

        ExpenseEntity expense = expenseRepository.findByIdAndUser_Name(expenseId,username)
                .orElseThrow(ExpenseNotFoundException::new);

        log.debug("Despesa encontrada com sucesso, ID: {}", expense.getId());

        return ExpenseResponseDTO.from(expense);
    }

    @Override
    public List<ExpenseResponseDTO> findAll(String username) {
        log.debug("Buscando todas as despesas do usuario: {} -- Finding all expenses for the user: {}", username, username);

        List<ExpenseEntity> expenses = expenseRepository.findAllByUser_Name(username);

        return ExpenseResponseDTO.from(expenses);
    }

    @Override
    @Transactional
    public ExpenseResponseDTO update(Long expenseId, String username, ExpenseUpdateRequestDTO request) {
        log.debug("Atualizando despesa ID: {} do usuário: {} --  id: {} user: {} ",
                expenseId, username, expenseId, username);

        ExpenseEntity expense = expenseRepository.findByIdAndUser_Name(expenseId,username)
                .orElseThrow(ExpenseNotFoundException::new);

        if(request.getName() != null && !request.getName().isBlank()) {
            expense.setName(request.getName());
        }
        if(request.getAmount() != null) {
            expense.setAmount(request.getAmount());
        }
        if(request.getDate() != null) {
            expense.setDate(request.getDate());
        }
        if(request.getCategory() != null) {
            expense.setCategory(request.getCategory());
        }
        if(request.getStatus() != null) {
            expense.setStatus(request.getStatus());
        }

        return ExpenseResponseDTO.from(expense);
    }

    @Override
    @Transactional
    public void deleteExpense(Long expenseId, String username) {
        log.debug("Excluindo despesa ID: {} do usuário: {} --  id: {} and user: {} ",
                expenseId, username, expenseId, username);

        ExpenseEntity expense = expenseRepository.findByIdAndUser_Name(expenseId,username)
                .orElseThrow(ExpenseNotFoundException::new);

        expenseRepository.delete(expense);

        log.debug("Despesa deletada com sucesso");
    }
}
