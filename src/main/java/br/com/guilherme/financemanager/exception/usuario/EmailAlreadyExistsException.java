package br.com.guilherme.financemanager.exception.usuario;

public class EmailAlreadyExistsException extends UserException {
    public EmailAlreadyExistsException() {
        super("Já existe um usuário cadastrado com este email");
    }
}
