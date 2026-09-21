package br.com.guilherme.financemanager.enums;

import lombok.Getter;

@Getter
public enum ExpenseStatus {
    PENDING("Pendente"),
    PAID("Pago");

    private final String descricao;

    ExpenseStatus(String descricao) {
        this.descricao = descricao;
    }
}
