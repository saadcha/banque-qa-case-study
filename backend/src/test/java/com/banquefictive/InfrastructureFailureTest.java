package com.banquefictive;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.dao.DataAccessResourceFailureException;

/** Fault injection at the persistence/audit boundary, not a real database outage. */
@SpringBootTest
class InfrastructureFailureTest {
 @Autowired VirementService service;
 @Autowired UtilisateurRepository users;
 @Autowired CompteRepository comptes;
 @SpyBean VirementRepository virements;
 @SpyBean AuditService audit;
 String email; Long source, destination;
 @BeforeEach void init(){
  email=UUID.randomUUID()+"@example.test";
  var u=users.save(new Utilisateur(email,"hash","CLIENT"));
  var v=users.save(new Utilisateur("b"+email,"hash","CLIENT"));
  source=comptes.save(new Compte(u,"Source","ACTIF","100.00")).id;
  destination=comptes.save(new Compte(v,"Dest","ACTIF","10.00")).id;
 }
 void verifierAucunDebit(){
  assertEquals(new BigDecimal("100.00"),comptes.findById(source).orElseThrow().solde);
  assertEquals(new BigDecimal("10.00"),comptes.findById(destination).orElseThrow().solde);
  assertEquals(0,service.historique(email,source).size());
 }
 VirementService.Demande demande(){return new VirementService.Demande(source,destination,"25.00");}
 @Test void panneEcritureVirementAnnuleSoldesEtPermetReprise(){
  doThrow(new DataAccessResourceFailureException("panne simulée")) .when(virements).saveAndFlush(any(Virement.class));
  assertThrows(DataAccessResourceFailureException.class,()->service.effectuer(email,"reprise",demande()));
  reset(virements);verifierAucunDebit();
  var operation=service.effectuer(email,"reprise",demande());
  assertEquals(operation.id(),service.effectuer(email,"reprise",demande()).id());
  assertEquals(new BigDecimal("75.00"),comptes.findById(source).orElseThrow().solde);
  assertEquals(new BigDecimal("35.00"),comptes.findById(destination).orElseThrow().solde);
  assertEquals(1,service.historique(email,source).size());
 }
 @Test void panneAuditEnCoursDeTransactionAnnuleVirement(){
  doThrow(new DataAccessResourceFailureException("audit indisponible simulé")).when(audit).succes(eq(email),eq("VIREMENT"),eq(source));
  assertThrows(DataAccessResourceFailureException.class,()->service.effectuer(email,"audit-en-panne",demande()));
  reset(audit);verifierAucunDebit();
 }
}
