package br.com.guilherme.financemanager;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

public class GeneratePasswordHash {
    public static void main(String[] args) {
        var encoder =
                Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

        String senha = System.getenv("PASSWORD_TO_HASH");

        if (senha == null || senha.isBlank()) {
            throw new IllegalArgumentException(
                    "Defina a variável PASSWORD_TO_HASH");
        }

        System.out.println(encoder.encode(senha));
    }
}
