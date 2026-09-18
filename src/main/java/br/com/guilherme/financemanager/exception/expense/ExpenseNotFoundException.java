package br.com.guilherme.financemanager.exception.expense;

public class ExpenseNotFoundException extends ExpenseException {
    public ExpenseNotFoundException() {
        super("Despesa não encontrada");
    }
}
