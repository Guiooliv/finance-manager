package br.com.guilherme.financemanager.repository;

import br.com.guilherme.financemanager.entity.ExpenseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExpenseRepository extends JpaRepository<ExpenseEntity, Long> {

    Optional<ExpenseEntity> findByIdAndUser_Name(Long id, String username);

    List<ExpenseEntity> findAllByUser_Name(String username);
}
