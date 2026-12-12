package com.banquefictive;
import jakarta.persistence.*;
@Entity
@Table(name="utilisateurs")
class Utilisateur {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false, unique=true) String email;
    @Column(nullable=false) String motDePasseHash;
    @Column(nullable=false) String role;
    @Column(nullable=false) boolean actif = true;
    @Column(nullable=false, length=120) String nomComplet = "Utilisateur de démonstration";
    Long getId() { return id; }
    boolean isActif() { return actif; }
    String getEmail() { return email; }
    String getNomComplet() { return nomComplet; }
    protected Utilisateur() {}
    Utilisateur(String email, String hash, String role) {this.email=email; this.motDePasseHash=hash; this.role=role;}
}
