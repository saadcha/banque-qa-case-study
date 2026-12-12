package com.banquefictive;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
class DemoData {
    @Bean CommandLineRunner seed(UtilisateurRepository utilisateurs, CompteRepository comptes, PasswordEncoder encoder, TransactionTemplate tx) {
        return args -> tx.executeWithoutResult(status -> {
            if (utilisateurs.count() != 0) return;
            var a=utilisateurs.save(new Utilisateur("client.a@example.test", encoder.encode("DemoClient123!"), "CLIENT"));
            var b=utilisateurs.save(new Utilisateur("client.b@example.test", encoder.encode("DemoClient123!"), "CLIENT"));
            utilisateurs.save(new Utilisateur("admin@example.test", encoder.encode("DemoAdmin123!"), "ADMIN"));
            comptes.save(new Compte(a,"Compte principal", "ACTIF", "5000.00"));
            comptes.save(new Compte(a,"Compte épargne", "ACTIF", "0.00"));
            comptes.save(new Compte(b,"Compte principal", "ACTIF", "1000.00"));
            comptes.save(new Compte(b,"Compte secondaire", "DESACTIVE", "0.00"));
        });
    }
}
