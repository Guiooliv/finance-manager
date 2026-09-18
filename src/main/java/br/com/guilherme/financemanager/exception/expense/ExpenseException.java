package br.com.guilherme.financemanager.exception.expense;

import br.com.guilherme.financemanager.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class ExpenseException extends ApplicationException {
    public ExpenseException(String message, HttpStatus status) {
        super(message, status);
    }
}

