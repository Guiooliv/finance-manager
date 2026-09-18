package br.com.guilherme.financemanager.repository;

import br.com.guilherme.financemanager.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {
}
