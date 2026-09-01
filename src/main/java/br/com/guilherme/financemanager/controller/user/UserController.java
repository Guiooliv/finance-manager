package br.com.guilherme.financemanager.controller.user;

import br.com.guilherme.financemanager.dto.user.UserCreateRequestDTO;
import br.com.guilherme.financemanager.dto.user.UserResponseDTO;
import br.com.guilherme.financemanager.dto.user.UserUpdateRequestDTO;
import br.com.guilherme.financemanager.service.user.UserService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Validated
@RestController
@RequestMapping("/users")
@AllArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable final Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<UserResponseDTO> findByName(@PathVariable final String name) {
        return ResponseEntity.ok(userService.findByName(name));
    }

    @PostMapping()
    public ResponseEntity<UserResponseDTO> createUser(@Valid @RequestBody final UserCreateRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(@PathVariable final Long id, @Valid @RequestBody final UserUpdateRequestDTO request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }
}
