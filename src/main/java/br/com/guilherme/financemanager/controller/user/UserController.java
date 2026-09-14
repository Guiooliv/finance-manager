package br.com.guilherme.financemanager.controller.user;

import br.com.guilherme.financemanager.dto.user.UserResponseDTO;
import br.com.guilherme.financemanager.dto.user.UserUpdateRequestDTO;
import br.com.guilherme.financemanager.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getCurrentUser(Authentication authentication) {
        return ResponseEntity.ok(userService.findByName(authentication.getName()));
    }

    @PatchMapping("/me")
    public ResponseEntity<UserResponseDTO> updateUser(Authentication authentication, @Valid @RequestBody final UserUpdateRequestDTO request) {
        return ResponseEntity.ok(userService.updateUser(authentication.getName(), request));
    }
}
