package br.com.guilherme.financemanager.service.user;

import br.com.guilherme.financemanager.dto.user.UserCreateRequestDTO;
import br.com.guilherme.financemanager.dto.user.UserResponseDTO;
import br.com.guilherme.financemanager.dto.user.UserUpdateRequestDTO;

public interface UserService {
    UserResponseDTO findById(Long id);

    UserResponseDTO findByName(String name);

    UserResponseDTO createUser(UserCreateRequestDTO request);

    UserResponseDTO updateUser(Long id, UserUpdateRequestDTO request);
}
