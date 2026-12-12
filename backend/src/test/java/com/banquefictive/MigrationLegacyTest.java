package com.banquefictive;
import java.nio.file.Path;
import java.sql.DriverManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import static org.junit.jupiter.api.Assertions.*;
class MigrationLegacyTest {
 @TempDir Path directory;
 @Test void migrationExpliciteConserveUneBaseV1() throws Exception {
  String url="jdbc:h2:file:"+directory.resolve("legacy").toAbsolutePath()+";DB_CLOSE_ON_EXIT=FALSE";
  try(var connection=DriverManager.getConnection(url,"sa","");var stmt=connection.createStatement()){
   ScriptUtils.executeSqlScript(connection,new ClassPathResource("db/migration/V1__schema_initial.sql"));
   stmt.executeUpdate("insert into utilisateurs(id,email,mot_de_passe_hash,role) values(77,'legacy@example.test','hash','CLIENT')");
   stmt.executeUpdate("insert into compte(id,nom,solde,statut,proprietaire_id) values(88,'Legacy',123.45,'ACTIF',77)");
  }
  String[] args={"--spring.datasource.url="+url,"--spring.datasource.username=sa","--spring.datasource.password=","--spring.flyway.baseline-on-migrate=true","--spring.jpa.hibernate.ddl-auto=validate","--server.port=0","--logging.level.root=ERROR"};
  try(var app=new SpringApplicationBuilder(BanqueApplication.class).registerShutdownHook(false).run(args)){
   var jdbc=app.getBean(JdbcTemplate.class);
   assertEquals("123.45",jdbc.queryForObject("select solde from compte where id=88",java.math.BigDecimal.class).toPlainString());
   assertEquals("Utilisateur de démonstration",jdbc.queryForObject("select nom_complet from utilisateurs where id=77",String.class));
   assertEquals(1,jdbc.queryForObject("select count(*) from utilisateurs",Integer.class));
   assertEquals(3,jdbc.queryForObject("select count(*) from \"flyway_schema_history\" where \"success\"=true and \"version\" is not null",Integer.class));
  }
 }
}
