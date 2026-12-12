package com.banquefictive;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import static org.junit.jupiter.api.Assertions.*;
class PersistenceTest {
 @TempDir Path directory;
 @Test void soldeHistoriqueEtIdempotenceSurviventAuRedemarrage(){
  String db="jdbc:h2:file:"+directory.resolve("banque").toAbsolutePath()+";DB_CLOSE_ON_EXIT=FALSE";
  String[] args={"--spring.datasource.url="+db,"--spring.jpa.hibernate.ddl-auto=validate","--server.port=0","--logging.level.root=ERROR"};
  Long id;
  try(var app=new SpringApplicationBuilder(BanqueApplication.class).registerShutdownHook(false).run(args)){
   var service=app.getBean(VirementService.class);
   id=service.effectuer("client.a@example.test","cle-persistante",new VirementService.Demande(1L,3L,"25.00")).id();
   app.getBean(RepriseService.class).preparer("client.a@example.test",new VirementService.Demande(1L,3L,"10.00"));
  }
  try(var app=new SpringApplicationBuilder(BanqueApplication.class).registerShutdownHook(false).run(args)){
   var service=app.getBean(VirementService.class);var repo=app.getBean(CompteRepository.class);
   assertEquals("4975.00",repo.findById(1L).orElseThrow().solde.toPlainString());
   assertEquals(id,service.effectuer("client.a@example.test","cle-persistante",new VirementService.Demande(1L,3L,"25.00")).id());
   assertEquals("4975.00",repo.findById(1L).orElseThrow().solde.toPlainString());
   assertEquals(1,service.historique("client.a@example.test",1L).size());
   var reprise=app.getBean(RepriseService.class);var pending=reprise.consulter("client.a@example.test");assertNotNull(pending);
   var effectue=reprise.executer("client.a@example.test",pending.id());assertEquals("EFFECTUE",effectue.statut());
   assertEquals(effectue.virementId(),reprise.executer("client.a@example.test",pending.id()).virementId());
   assertEquals("4965.00",repo.findById(1L).orElseThrow().solde.toPlainString());
   assertTrue(app.getBean(AuditRepository.class).findAll().stream().anyMatch(e->e.action.equals("VIREMENT")));
  }
 }
}
