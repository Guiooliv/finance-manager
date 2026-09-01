package br.com.guilherme.financemanager.repository;

import br.com.guilherme.financemanager.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByName(String name);

    boolean existsByEmail(String email);
}
