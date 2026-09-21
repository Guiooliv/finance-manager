package br.com.guilherme.financemanager.exception.usuario;

import br.com.guilherme.financemanager.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public abstract class UserException extends ApplicationException {
    UserException(String message, HttpStatus status) {
        super(message, status);
    }
}
