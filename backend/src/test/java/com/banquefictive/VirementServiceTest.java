package com.banquefictive;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class VirementServiceTest {
 @Autowired VirementService service; @Autowired CompteRepository comptes; @Autowired UtilisateurRepository users;
 Long a,b,other; String email, autreEmail;
 @BeforeEach void setup(){String suffix=UUID.randomUUID().toString(); email=suffix+"@example.test"; var u=users.save(new Utilisateur(email,"hash","CLIENT")); autreEmail="b"+email; var v=users.save(new Utilisateur(autreEmail,"hash","CLIENT")); a=comptes.save(new Compte(u,"A","ACTIF","5000.00")).id; b=comptes.save(new Compte(v,"B","ACTIF","1000.00")).id; other=comptes.save(new Compte(v,"C","DESACTIVE","0.00")).id;}
 VirementService.Demande demande(String m){return new VirementService.Demande(a,b,m);}
 @Test void virementEtIdempotence(){var x=service.effectuer(email,"cle",demande("100.00"));var y=service.effectuer(email,"cle",demande("100.0"));assertEquals(x.id(),y.id());assertEquals(new BigDecimal("4900.00"),comptes.findById(a).orElseThrow().solde);assertEquals(new BigDecimal("1100.00"),comptes.findById(b).orElseThrow().solde);assertEquals(1,service.historique(email,a).size());assertThrows(ResponseStatusException.class,()->service.effectuer(email,"cle",demande("200")));}
 @Test void rejetsSansModification(){for(String m:new String[]{"0","-1","1.001","5000.01","10000.01"}) assertThrows(ResponseStatusException.class,()->service.effectuer(email,UUID.randomUUID().toString(),demande(m)));assertThrows(ResponseStatusException.class,()->service.effectuer(email,"inactive",new VirementService.Demande(a,other,"1")));assertEquals(new BigDecimal("5000.00"),comptes.findById(a).orElseThrow().solde);}
 @Test void protegeHistorique(){assertThrows(ResponseStatusException.class,()->service.historique(email,b));}
 @Test void concurrenceNePermetPasDecouvert() throws Exception {var pool=Executors.newFixedThreadPool(2);try{var gate=new CountDownLatch(1);Callable<Boolean> task=()->{gate.await();try{service.effectuer(email,UUID.randomUUID().toString(),demande("4000"));return true;}catch(ResponseStatusException e){return false;}};var x=pool.submit(task);var y=pool.submit(task);gate.countDown();assertNotEquals(x.get(20,TimeUnit.SECONDS),y.get(20,TimeUnit.SECONDS));assertEquals(new BigDecimal("1000.00"),comptes.findById(a).orElseThrow().solde);}finally{pool.shutdownNow();}}
 @Test void deuxDemandesIdentiquesSimultanees() throws Exception {
  var pool=Executors.newFixedThreadPool(2);
  try {var gate=new CountDownLatch(1); Callable<VirementService.Resultat> task=()->{gate.await();return service.effectuer(email,"meme-cle",demande("100.00"));};var x=pool.submit(task);var y=pool.submit(task);gate.countDown();assertEquals(x.get(20,TimeUnit.SECONDS).id(),y.get(20,TimeUnit.SECONDS).id());assertEquals(new BigDecimal("4900.00"),comptes.findById(a).orElseThrow().solde);assertEquals(new BigDecimal("1100.00"),comptes.findById(b).orElseThrow().solde);assertEquals(1,service.historique(email,a).size());}finally{pool.shutdownNow();}
 }

 @Test void virementsOpposesConserventTotalSansInterblocage() throws Exception {
  String autre=autreEmail;
  var pool=Executors.newFixedThreadPool(2);var gate=new CountDownLatch(1);
  try {var x=pool.submit(()->{gate.await();return service.effectuer(email,"sens-a",new VirementService.Demande(a,b,"100"));});
   var y=pool.submit(()->{gate.await();return service.effectuer(autre,"sens-b",new VirementService.Demande(b,a,"75"));});
   gate.countDown();x.get(20,TimeUnit.SECONDS);y.get(20,TimeUnit.SECONDS);
   assertEquals(new BigDecimal("4975.00"),comptes.findById(a).orElseThrow().solde);
   assertEquals(new BigDecimal("1025.00"),comptes.findById(b).orElseThrow().solde);
   assertEquals(new BigDecimal("6000.00"),comptes.findById(a).orElseThrow().solde.add(comptes.findById(b).orElseThrow().solde));
   assertEquals(2,service.historique(email,a).size());
  }finally{pool.shutdownNow();}
 }

}
