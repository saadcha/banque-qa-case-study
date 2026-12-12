package com.banquefictive;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
class Compte {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(optional=false, fetch=FetchType.LAZY) Utilisateur proprietaire;
    @Column(nullable=false) String nom;
    @Column(nullable=false) String statut;
    @Column(nullable=false, precision=19, scale=2) BigDecimal solde;
    Long getId() { return id; }
    protected Compte() {}
    Compte(Utilisateur proprietaire, String nom, String statut, String solde) {
        this.proprietaire=proprietaire; this.nom=nom; this.statut=statut; this.solde=new BigDecimal(solde);
    }
}
