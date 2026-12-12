package com.banquefictive;
import static org.junit.jupiter.api.Assertions.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
@SpringBootTest
class RepriseTest {
 @Autowired RepriseService reprise; @Autowired UtilisateurRepository utilisateurs; @Autowired CompteRepository comptes;
 @Test void repriseIsolationEtDoubleExecution(){
  String email=UUID.randomUUID()+"@example.test";var user=utilisateurs.save(new Utilisateur(email,"x","CLIENT"));
  var other=utilisateurs.save(new Utilisateur("b"+email,"x","CLIENT"));
  Long a=comptes.save(new Compte(user,"A","ACTIF","1000.00")).id,b=comptes.save(new Compte(other,"B","ACTIF","0.00")).id;
  var d=reprise.preparer(email,new VirementService.Demande(a,b,"100"));assertEquals(d.id(),reprise.consulter(email).id());
  assertThrows(ResponseStatusException.class,()->reprise.executer(other.email,d.id()));
  assertThrows(ResponseStatusException.class,()->reprise.preparer(email,new VirementService.Demande(a,b,"101")));
  var r=reprise.executer(email,d.id());assertEquals("EFFECTUE",r.statut());assertEquals(r.virementId(),reprise.executer(email,d.id()).virementId());
  assertEquals("900.00",comptes.findById(a).orElseThrow().solde.toPlainString());
  assertThrows(ResponseStatusException.class,()->reprise.supprimer(email,d.id(),"PREPARE"));
  reprise.supprimer(email,d.id(),"EFFECTUE");assertNull(reprise.consulter(email));
 }
}
