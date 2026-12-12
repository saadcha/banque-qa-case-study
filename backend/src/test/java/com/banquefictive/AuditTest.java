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
class AuditTest {
 @Autowired MockMvc mvc;
 @Test void conserveRejetSansSecrets() throws Exception {
  mvc.perform(post("/api/auth/login").with(csrf()).param("username","client.a@example.test").param("password","SECRET_INCORRECT")) .andExpect(status().isUnauthorized());
  mvc.perform(post("/api/transfers").with(user("client.a@example.test").roles("CLIENT")).with(csrf()).header("Idempotency-Key","secret-key-test").contentType(MediaType.APPLICATION_JSON).content("{\"sourceId\":1,\"destinationId\":3,\"montant\":\"0\"}")) .andExpect(status().isBadRequest());
  mvc.perform(get("/api/admin/audit").with(user("admin@example.test").roles("ADMIN"))).andExpect(status().isOk()).andExpect(jsonPath("$[?(@.action == 'CONNEXION')].resultat").value(hasItem("ECHEC"))).andExpect(jsonPath("$[?(@.action == 'VIREMENT')].resultat").value(hasItem("ECHEC"))).andExpect(content().string(not(containsString("SECRET_INCORRECT")))).andExpect(content().string(not(containsString("secret-key-test"))));
 }
}
