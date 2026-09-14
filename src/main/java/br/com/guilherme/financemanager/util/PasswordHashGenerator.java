package br.com.guilherme.financemanager.util;

import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;

import java.util.Scanner;

@SuppressWarnings("java:S106")
public class PasswordHashGenerator {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Digite a senha: ");
        String password = scanner.nextLine();

        if (password.isBlank()) {
            throw new IllegalArgumentException("A senha não pode estar vazia.");
        }

        var encoder = Argon2PasswordEncoder.defaultsForSpringSecurity_v5_8();

        System.out.println("\nHash:");
        System.out.println(encoder.encode(password));
    }
}
