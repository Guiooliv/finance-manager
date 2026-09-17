package br.com.guilherme.financemanager.service.auth;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtEncodingException;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    @Mock
    private JwtEncoder jwtEncoder;

    @InjectMocks
    private TokenService service;

    private final Authentication authentication =
            UsernamePasswordAuthenticationToken.authenticated("guilherme", null, List.of());

    @Test
    void shouldEncodeExpectedClaimsAndReturnTokenValue() {
        Jwt encodedJwt = Jwt.withTokenValue("encoded-token")
                .header("alg", "RS256")
                .subject("guilherme")
                .build();
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(encodedJwt);

        Instant before = Instant.now();
        String token = service.generateToken(authentication);
        Instant after = Instant.now();

        assertThat(token).isEqualTo("encoded-token");
        ArgumentCaptor<JwtEncoderParameters> captor = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(captor.capture());
        JwtClaimsSet claims = captor.getValue().getClaims();
        assertThat(claims.getClaimAsString("iss")).isEqualTo("finance-manager");
        assertThat(claims.getSubject()).isEqualTo("guilherme");
        // Check the actual invocation interval, without sleeps or an exact wall-clock expectation.
        assertThat(claims.getIssuedAt()).isBetween(before, after);
        assertThat(claims.getExpiresAt()).isEqualTo(Objects.requireNonNull(claims.getIssuedAt()).plus(Duration.ofMinutes(30)));
    }

    @Test
    void shouldPropagateEncodingFailure() {
        JwtEncodingException failure = new JwtEncodingException("Unable to encode token");
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenThrow(failure);

        assertThatThrownBy(() -> service.generateToken(authentication)).isSameAs(failure);
    }
}
