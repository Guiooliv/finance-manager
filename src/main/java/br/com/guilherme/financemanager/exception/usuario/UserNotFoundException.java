package br.com.guilherme.financemanager.exception.usuario;

import org.springframework.http.HttpStatus;

public class UserNotFoundException extends UserException {
    public UserNotFoundException() {
        super("Usuário não encontrado", HttpStatus.NOT_FOUND);
    }
}
