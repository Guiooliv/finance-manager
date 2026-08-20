package br.com.guilherme.financemanager.service.user;

import br.com.guilherme.financemanager.dto.user.UserCreateRequestDTO;
import br.com.guilherme.financemanager.dto.user.UserResponseDTO;
import br.com.guilherme.financemanager.dto.user.UserUpdateRequestDTO;
import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.exception.usuario.UserNotFoundException;
import br.com.guilherme.financemanager.repository.UserRepository;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponseDTO findById(Long id) {
        log.debug("Buscando usuário por ID: {} -- Finding user by id: {}", id, id);

        UserEntity userEntity = userRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);

        log.debug("User found successfully, ID: {}", id);

        return UserResponseDTO.from(userEntity);
    }

    @Override
    public UserResponseDTO findByName(String name) {
        log.debug("Buscando usuário por NOME: {} -- Finding user by NAME: {}", name, name);

        UserEntity userEntity = userRepository.findByName(name)
                .orElseThrow(UserNotFoundException::new);

        log.debug("Usuário encontrado com sucesso, NOME: {} -- User found successfully, NAME: {}", name, name);

        return UserResponseDTO.from(userEntity);
    }

    @Override
    public UserResponseDTO createUser(UserCreateRequestDTO request) {
        return null;
    }

    @Override
    public UserResponseDTO updateUser(Long id, UserUpdateRequestDTO request) {
        return null;
    }
}
