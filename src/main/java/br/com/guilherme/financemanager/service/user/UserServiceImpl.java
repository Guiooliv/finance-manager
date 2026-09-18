package br.com.guilherme.financemanager.service.user;

import br.com.guilherme.financemanager.dto.user.UserResponseDTO;
import br.com.guilherme.financemanager.dto.user.UserUpdateRequestDTO;
import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.exception.usuario.EmailAlreadyExistsException;
import br.com.guilherme.financemanager.exception.usuario.UserNotFoundException;
import br.com.guilherme.financemanager.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;

@Slf4j
@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    @Override
    public @NonNull UserResponseDTO findByName(@NonNull final String name) {
        log.debug("Buscando usuário por NOME: {} -- Finding user by NAME: {}", name, name);

        UserEntity userEntity = userRepository.findByName(name)
                .orElseThrow(UserNotFoundException::new);

        log.debug("Usuário encontrado com sucesso, NOME: {} -- User found successfully, NAME: {}", name, name);

        return UserResponseDTO.from(userEntity);
    }

    @Override
    @Transactional
    public @NonNull UserResponseDTO updateUser(@NonNull final String name, @NonNull final UserUpdateRequestDTO request) {
        log.debug("Atualizando usuário: {} -- Updating user: {}", name, name);

        UserEntity userEntity = userRepository.findByName(name)
                .orElseThrow(UserNotFoundException::new);

        if(request.getEmail() != null) {
            String emailNormalized = request.getEmail().trim().toLowerCase();

            if(!emailNormalized.equals(userEntity.getEmail())) {
                validateEmail(emailNormalized);
                userEntity.setEmail(emailNormalized);
            }
        }
        if(request.getPassword() != null) {
            userEntity.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        userEntity.setUpdatedAt(LocalDateTime.now(ZoneId.of("America/Fortaleza")));

        return UserResponseDTO.from(userEntity);
    }

    private void validateEmail(@NonNull final String email) {
        if(userRepository.existsByEmail(email)) {
            log.warn("Email duplicado, email: {} ", email);

            throw new EmailAlreadyExistsException();
        }
    }
}
