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
@SpringBootTest @AutoConfigureMockMvc
class AdminTest {
 @Autowired MockMvc mvc;
 @Test void droitsStatutEtAudit() throws Exception {
  var client=user("client.a@example.test").roles("CLIENT"); var admin=user("admin@example.test").roles("ADMIN");
  mvc.perform(get("/api/admin/accounts").with(client)).andExpect(status().isForbidden());
  mvc.perform(get("/api/admin/accounts").with(admin)).andExpect(status().isOk()).andExpect(jsonPath("$[0].proprietaire").isNotEmpty());
  mvc.perform(patch("/api/admin/accounts/1/status").with(admin).contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"DESACTIVE\"}")).andExpect(status().isForbidden());
  mvc.perform(patch("/api/admin/accounts/1/status").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"DESACTIVE\"}")).andExpect(status().isNoContent());
  mvc.perform(get("/api/admin/audit").with(admin)).andExpect(status().isOk()).andExpect(jsonPath("$[?(@.action == 'STATUT_DESACTIVE')].resultat").value(org.hamcrest.Matchers.hasItem("SUCCES")));
  mvc.perform(patch("/api/admin/accounts/1/status").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"ACTIF\"}")).andExpect(status().isNoContent());
 }
}
