package com.banquefictive;
import java.time.Instant;
import jakarta.persistence.*;
@Entity
class AuditEvent {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
 @Column(nullable=false,length=255) String acteur;
 @Column(nullable=false,length=80) String action;
 Long compteId;
 Long clientId;
 @Column(nullable=false,length=20) String resultat;
 @Column(nullable=false) Instant date;
 protected AuditEvent() {}
 AuditEvent(String acteur,String action,Long compteId,Long clientId,String resultat){this(acteur,action,compteId,resultat);this.clientId=clientId;}
 AuditEvent(String acteur,String action,Long compteId,String resultat){this.acteur=acteur;this.action=action;this.compteId=compteId;this.resultat=resultat;this.date=Instant.now();}
}
