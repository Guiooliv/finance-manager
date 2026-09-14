package br.com.guilherme.financemanager.service.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtEncoder jwtEncoder;

    public String generateToken(Authentication authentication) {
        Instant now = Instant.now();

        JwtClaimsSet jwtClaimsSet = JwtClaimsSet.builder()
                .issuer("finance-manager")
                .subject(authentication.getName())
                .issuedAt(now)
                .expiresAt(now.plus(Duration.ofMinutes(30)))
                .build();

        Jwt jwt = jwtEncoder.encode(JwtEncoderParameters.from(jwtClaimsSet));

        return jwt.getTokenValue();
    }
}
