package br.com.guilherme.financemanager.service.user;

import br.com.guilherme.financemanager.dto.user.UserResponseDTO;
import br.com.guilherme.financemanager.dto.user.UserUpdateRequestDTO;

public interface UserService {

    UserResponseDTO findByName(String name);

    UserResponseDTO updateUser(String name, UserUpdateRequestDTO request);
}
