package br.com.guilherme.financemanager.enums;

import lombok.Getter;

@Getter
public enum ExpenseCategory {
    FOOD("Alimentação"),
    TRANSPORT("Transporte"),
    CAREER("Carreira"),
    HEALTH("Saúde"),
    LEISURE("Lazer"),
    HOME("Casa"),
    SUBSCRIPTION("Assinatura"),
    OTHER("Outros");

    private final String descricao;

    ExpenseCategory(String descricao) {
        this.descricao = descricao;
    }
}
