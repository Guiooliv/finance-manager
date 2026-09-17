package br.com.guilherme.financemanager.service.auth;

import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @Test
    void shouldLoadExistingUserWithStoredPasswordAndUserRole() {
        UserEntity user = UserEntity.builder()
                .name("guilherme")
                .passwordHash("stored-password-hash")
                .build();
        when(userRepository.findByName("guilherme")).thenReturn(Optional.of(user));

        UserDetails result = service.loadUserByUsername("guilherme");

        assertThat(result.getUsername()).isEqualTo("guilherme");
        assertThat(result.getPassword()).isEqualTo("stored-password-hash");
        assertThat(result.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER");
    }

    @Test
    void shouldRejectUnknownUser() {
        when(userRepository.findByName("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.loadUserByUsername("unknown"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
