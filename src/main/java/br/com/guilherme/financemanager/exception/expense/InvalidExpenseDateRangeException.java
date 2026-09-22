package br.com.guilherme.financemanager.exception.expense;

import org.springframework.http.HttpStatus;

public class InvalidExpenseDateRangeException extends ExpenseException {
    public InvalidExpenseDateRangeException() {
        super("A data inicial não pode ser posterior à data final", HttpStatus.BAD_REQUEST);
    }
}
