package br.com.guilherme.financemanager.exception.usuario;

public class UserNotFoundException extends UserException {
    public UserNotFoundException() {
        super("Usuário não encontrado");
    }
}
