package com.banquefictive;
import jakarta.persistence.*;
import java.util.UUID;
@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames="auteur_id"))
class DemandeEnAttente {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @OneToOne(optional=false,fetch=FetchType.LAZY) Utilisateur auteur;
 @Column(nullable=false) Long sourceId;
 @Column(nullable=false) Long destinationId;
 @Column(nullable=false,length=20) String montant;
 @Column(nullable=false,unique=true,length=36) String cle;
 @Column(nullable=false,length=20) String statut;
 Long virementId;
 protected DemandeEnAttente() {}
 DemandeEnAttente(Utilisateur a,VirementService.Demande d){auteur=a;sourceId=d.sourceId();destinationId=d.destinationId();montant=d.montant();cle=UUID.randomUUID().toString();statut="PREPARE";}
}
