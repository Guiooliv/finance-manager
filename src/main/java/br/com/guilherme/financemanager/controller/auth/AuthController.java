package br.com.guilherme.financemanager.controller.auth;

import br.com.guilherme.financemanager.dto.auth.LoginRequestDTO;
import br.com.guilherme.financemanager.dto.auth.LoginResponseDTO;
import br.com.guilherme.financemanager.service.auth.TokenService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/auth")
@AllArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody final LoginRequestDTO loginRequestDTO) {

        Authentication authentication = UsernamePasswordAuthenticationToken.unauthenticated(loginRequestDTO.getUsername(), loginRequestDTO.getPassword());

        Authentication authenticated = authenticationManager.authenticate(authentication);

        String token =  tokenService.generateToken(authenticated);

        return ResponseEntity.ok(LoginResponseDTO.builder().token(token).build());
    }
}
