package br.com.guilherme.financemanager.service.auth;

import br.com.guilherme.financemanager.entity.UserEntity;
import br.com.guilherme.financemanager.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@AllArgsConstructor
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public @NonNull UserDetails loadUserByUsername(@NonNull String name) throws UsernameNotFoundException {
        UserEntity userEntity = userRepository.findByName(name)
                .orElseThrow(() -> new UsernameNotFoundException(name));

        return User.builder()
                .username(userEntity.getName())
                .password(userEntity.getPasswordHash())
                .roles("USER")
                .build();
    }
}
