package com.banquefictive;
import jakarta.persistence.*;
@Entity
@Table(name="utilisateurs")
class Utilisateur {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false, unique=true) String email;
    @Column(nullable=false) String motDePasseHash;
    @Column(nullable=false) String role;
    Long getId() { return id; }
    String getEmail() { return email; }
    protected Utilisateur() {}
    Utilisateur(String email, String hash, String role) {this.email=email; this.motDePasseHash=hash; this.role=role;}
}
