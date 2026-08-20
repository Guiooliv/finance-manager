package br.com.guilherme.financemanager.exception.usuario;

public class UserException extends RuntimeException {
    private static final String DEFAULT_MESSAGE =
            "Ocorreu um erro ao processar os dados do usuário";

    public UserException() {
        super(DEFAULT_MESSAGE);
    }

    public UserException(String message) {
        super(message);
    }
}
