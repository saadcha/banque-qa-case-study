package com.banquefictive;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
@Service
class AuditService {
 private final AuditRepository repo;
 AuditService(AuditRepository repo){this.repo=repo;}
 // Pour les échecs : transaction indépendante de la transaction métier annulée.
 @Transactional(propagation=Propagation.REQUIRES_NEW)
 public void echec(String acteur,String action,Long compteId){repo.save(new AuditEvent(safe(acteur),action,compteId,"ECHEC"));}
 @Transactional(propagation=Propagation.REQUIRES_NEW)
 public void echecClient(String acteur,String action,Long clientId){repo.save(new AuditEvent(safe(acteur),action,null,clientId,"ECHEC"));}
 @Transactional
 public void succes(String acteur,String action,Long compteId){repo.save(new AuditEvent(safe(acteur),action,compteId,"SUCCES"));}
 private String safe(String acteur){return acteur==null||acteur.isBlank()?"ANONYME":acteur.substring(0,Math.min(255,acteur.length()));}
}
