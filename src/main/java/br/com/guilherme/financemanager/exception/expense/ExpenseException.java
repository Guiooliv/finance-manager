package br.com.guilherme.financemanager.exception.expense;

import br.com.guilherme.financemanager.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public abstract class ExpenseException extends ApplicationException {
    ExpenseException(String message, HttpStatus status) {
        super(message, status);
    }
}

