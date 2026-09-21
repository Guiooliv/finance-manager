package br.com.guilherme.financemanager.exception.usuario;

import org.springframework.http.HttpStatus;

public class EmailAlreadyExistsException extends UserException {
    public EmailAlreadyExistsException() {
        super("Já existe um usuário cadastrado com este email", HttpStatus.CONFLICT);
    }
}
