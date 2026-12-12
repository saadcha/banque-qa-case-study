package com.banquefictive;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.*;
@SpringBootTest @AutoConfigureMockMvc
class ClientsTest {
 @Autowired MockMvc mvc;
 @Test void creationClientControleEtAudit() throws Exception {
  var admin=user("admin@example.test").roles("ADMIN");var client=user("client.a@example.test").roles("CLIENT");
  String body="{\"nom\":\"Test QA\",\"email\":\"nouveau@example.test\",\"motDePasse\":\"MotDePasse123!\"}";
  mvc.perform(post("/api/admin/clients").with(client).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isForbidden());
  mvc.perform(post("/api/admin/clients").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isCreated()).andExpect(jsonPath("$.email").value("nouveau@example.test")).andExpect(content().string(not(containsString("MotDePasse123!"))));
  mvc.perform(post("/api/admin/clients").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isConflict());
  mvc.perform(post("/api/auth/login").with(csrf()).param("username","nouveau@example.test").param("password","MotDePasse123!")).andExpect(status().isNoContent());
  mvc.perform(get("/api/accounts").with(user("nouveau@example.test").roles("CLIENT"))).andExpect(jsonPath("$[0].solde").value("0.00"));
  mvc.perform(get("/api/admin/audit").with(admin)).andExpect(content().string(not(containsString("MotDePasse123!")))).andExpect(jsonPath("$[?(@.action == 'CREATION_CLIENT')].resultat").value(hasItems("SUCCES","ECHEC")));
 }
}
