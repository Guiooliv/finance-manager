package br.com.guilherme.financemanager.exception.expanse;

public class ExpenseNotFoundException extends ExpenseException {
    public ExpenseNotFoundException() {
        super("Usuário não encontrado");
    }
}
