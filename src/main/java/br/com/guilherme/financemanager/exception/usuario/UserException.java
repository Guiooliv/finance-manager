package br.com.guilherme.financemanager.exception.usuario;

import br.com.guilherme.financemanager.exception.ApplicationException;
import org.springframework.http.HttpStatus;

public class UserException extends ApplicationException {
    public UserException(String message, HttpStatus status) {
        super(message, status);
    }
}
