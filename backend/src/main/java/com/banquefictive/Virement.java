package com.banquefictive;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
@Entity
@Table(uniqueConstraints=@UniqueConstraint(columnNames={"auteur_id","cle_idempotence"}))
class Virement {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) Utilisateur auteur;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) Compte source;
 @ManyToOne(optional=false,fetch=FetchType.LAZY) Compte destination;
 @Column(nullable=false,precision=19,scale=2) BigDecimal montant;
 @Column(name="cle_idempotence",nullable=false,length=100) String cle;
 @Column(nullable=false) Instant date;
 protected Virement() {}
 Virement(Utilisateur a, Compte s, Compte d, BigDecimal m, String c){auteur=a;source=s;destination=d;montant=m;cle=c;date=Instant.now();}
}
