package br.com.guilherme.financemanager.exception.expense;

public class ExpenseException extends RuntimeException {
    private static final String DEFAULT_MESSAGE = "Ocorreu um erro ao processar os dados da despesa";

    public ExpenseException() {
        super(DEFAULT_MESSAGE);
    }

    public ExpenseException(String message) {
            super(message);
    }
}

