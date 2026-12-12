package com.banquefictive;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import java.util.Map;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
class RestAssuredApiTest {
 @LocalServerPort int port;
 @BeforeEach void setup(){RestAssured.baseURI="http://127.0.0.1";RestAssured.port=port;}
 record Session(String cookie,String token,String header) {}
 Session login(String email,String password){
  Response csrf=given().get("/api/csrf").then().statusCode(200).extract().response();
  Response login=given().cookie("JSESSIONID",csrf.cookie("JSESSIONID")).header(csrf.path("headerName"),csrf.path("token")).formParam("username",email).formParam("password",password).post("/api/auth/login").then().statusCode(204).extract().response();
  String cookie=login.cookie("JSESSIONID")!=null?login.cookie("JSESSIONID"):csrf.cookie("JSESSIONID");
  Response fresh=given().cookie("JSESSIONID",cookie).get("/api/csrf").then().statusCode(200).extract().response();
  return new Session(cookie,fresh.path("token"),fresh.path("headerName"));
 }
 @Test void anonymeRefuseEtSantePublique(){given().get("/api/health").then().statusCode(200).body("status",equalTo("ok"));given().get("/api/accounts").then().statusCode(401);}
 @Test void clientNeVoitPasAdministrationNiHistoriqueAutrui(){var s=login("client.a@example.test","DemoClient123!");given().cookie("JSESSIONID",s.cookie()).get("/api/admin/clients").then().statusCode(403);given().cookie("JSESSIONID",s.cookie()).get("/api/accounts/3/transactions").then().statusCode(404);}
 @Test void csrfEtMontantsInvalides(){var s=login("client.a@example.test","DemoClient123!");Map<String,Object> body=Map.of("sourceId",1,"destinationId",3,"montant","0");given().cookie("JSESSIONID",s.cookie()).contentType("application/json").header("Idempotency-Key","ra-csrf").body(body).post("/api/transfers").then().statusCode(403);for(String m:new String[]{"0","-1","1.001","10000.01"})given().cookie("JSESSIONID",s.cookie()).header(s.header(),s.token()).header("Idempotency-Key","ra-"+m).contentType("application/json").body(Map.of("sourceId",1,"destinationId",3,"montant",m)).post("/api/transfers").then().statusCode(400);}
 @Test void adminPeutListerClients(){var s=login("admin@example.test","DemoAdmin123!");given().cookie("JSESSIONID",s.cookie()).get("/api/admin/clients").then().statusCode(200).body("email",hasItem("client.a@example.test"));}
 @Test void archivageInvalideUneSessionExistante(){
  var admin=login("admin@example.test","DemoAdmin123!");String email="ra-"+java.util.UUID.randomUUID()+"@example.test";
  int id=given().cookie("JSESSIONID",admin.cookie()).header(admin.header(),admin.token()).contentType("application/json").body(Map.of("nom","Client test","email",email,"motDePasse","DemoClient123!"))
      .post("/api/admin/clients").then().statusCode(201).extract().path("id");
  var client=login(email,"DemoClient123!");
  given().cookie("JSESSIONID",client.cookie()).get("/api/accounts").then().statusCode(200);
  given().cookie("JSESSIONID",admin.cookie()).header(admin.header(),admin.token()).delete("/api/admin/clients/"+id).then().statusCode(204);
  given().cookie("JSESSIONID",client.cookie()).get("/api/accounts").then().statusCode(401);
 }

 @Test void detailDroitsArchivageEtAudit(){
  var client=login("client.a@example.test","DemoClient123!");
  given().cookie("JSESSIONID",client.cookie()).get("/api/admin/accounts/1").then().statusCode(403);
  var admin=login("admin@example.test","DemoAdmin123!");
  given().cookie("JSESSIONID",admin.cookie()).get("/api/admin/accounts/1").then().statusCode(200).body("compte.id",equalTo(1)).body("operations",notNullValue());
  given().cookie("JSESSIONID",admin.cookie()).get("/api/admin/accounts/999999").then().statusCode(404);
  int id=given().cookie("JSESSIONID",admin.cookie()).get("/api/admin/clients").then().statusCode(200).extract().jsonPath().getInt("find { it.email == 'client.a@example.test' }.id");
  given().cookie("JSESSIONID",admin.cookie()).header(admin.header(),admin.token()).delete("/api/admin/clients/"+id).then().statusCode(409);
  given().cookie("JSESSIONID",admin.cookie()).header(admin.header(),admin.token()).contentType("application/json").body("{").patch("/api/admin/clients/"+id).then().statusCode(400);
  var events=given().cookie("JSESSIONID",admin.cookie()).get("/api/admin/audit").then().statusCode(200).extract().body().asString();
  org.junit.jupiter.api.Assertions.assertTrue(events.contains("CONSULTATION_COMPTE"));
  org.junit.jupiter.api.Assertions.assertTrue(events.contains("ARCHIVAGE_CLIENT"));
  org.junit.jupiter.api.Assertions.assertTrue(events.contains("REQUETE_INVALIDE"));
  org.junit.jupiter.api.Assertions.assertFalse(events.contains("DemoClient123!"));
 }

 @Test void rejeuEtConflitClePreserventSoldes(){
  var s=login("client.a@example.test","DemoClient123!");String key="ra-rejeu-"+java.util.UUID.randomUUID();
  var corps=Map.of("sourceId",1,"destinationId",3,"montant","1.00");
  int id=given().cookie("JSESSIONID",s.cookie()).header(s.header(),s.token()).header("Idempotency-Key",key).contentType("application/json").body(corps).post("/api/transfers").then().statusCode(200).extract().path("id");
  given().cookie("JSESSIONID",s.cookie()).header(s.header(),s.token()).header("Idempotency-Key",key).contentType("application/json").body(corps).post("/api/transfers").then().statusCode(200).body("id",equalTo(id));
  given().cookie("JSESSIONID",s.cookie()).header(s.header(),s.token()).header("Idempotency-Key",key).contentType("application/json").body(Map.of("sourceId",1,"destinationId",3,"montant","2.00")).post("/api/transfers").then().statusCode(409);
  var entries=given().cookie("JSESSIONID",s.cookie()).get("/api/accounts/1/transactions").then().statusCode(200).extract().jsonPath().getList("findAll { it.id == "+id+" }");
  org.junit.jupiter.api.Assertions.assertEquals(1,entries.size());
 }

}
