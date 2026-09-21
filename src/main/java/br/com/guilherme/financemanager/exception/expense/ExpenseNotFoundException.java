package br.com.guilherme.financemanager.exception.expense;

import org.springframework.http.HttpStatus;

public class ExpenseNotFoundException extends ExpenseException {
    public ExpenseNotFoundException() {
        super("Despesa não encontrada", HttpStatus.NOT_FOUND);
    }
}
