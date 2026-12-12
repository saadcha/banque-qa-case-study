package com.banquefictive;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class ClientLifecycleTest {
 @Autowired MockMvc mvc; @Autowired ObjectMapper json;
 @Test void modifierArchiverEtProtegerLesDonnees() throws Exception {
  var admin=user("admin@example.test").roles("ADMIN");var c=user("client.a@example.test").roles("CLIENT");
  var creation=mvc.perform(post("/api/admin/clients").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"Ancien\",\"email\":\"cycle@example.test\",\"motDePasse\":\"MotDePasse123!\"}")).andExpect(status().isCreated()).andReturn();
  long id=json.readTree(creation.getResponse().getContentAsString()).get("id").asLong();
  mvc.perform(patch("/api/admin/clients/"+id).with(c).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}" )).andExpect(status().isForbidden());
  mvc.perform(patch("/api/admin/clients/"+id).with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"nom\":\"Nouveau\",\"email\":\"cycle2@example.test\"}")).andExpect(status().isOk()).andExpect(jsonPath("$.nom").value("Nouveau"));
  var comptes=mvc.perform(get("/api/admin/accounts").with(admin)).andExpect(status().isOk()).andReturn();
  long compteId=-1;for(var node:json.readTree(comptes.getResponse().getContentAsString())) if(node.get("proprietaire").asText().equals("cycle2@example.test"))compteId=node.get("id").asLong();
  org.junit.jupiter.api.Assertions.assertTrue(compteId>0);
  mvc.perform(delete("/api/admin/clients/"+id).with(admin).with(csrf())).andExpect(status().isNoContent());
  mvc.perform(patch("/api/admin/accounts/"+compteId+"/status").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"statut\":\"ACTIF\"}")).andExpect(status().isConflict());
  mvc.perform(get("/api/accounts").with(user("cycle2@example.test").roles("CLIENT"))).andExpect(status().isUnauthorized());
  mvc.perform(post("/api/auth/login").with(csrf()).param("username","cycle2@example.test").param("password","MotDePasse123!")).andExpect(status().isUnauthorized());
  mvc.perform(get("/api/admin/clients").with(admin)).andExpect(jsonPath("$[?(@.email == 'cycle2@example.test')].actif").value(hasItem(false)));
  mvc.perform(get("/api/admin/audit").with(admin)).andExpect(jsonPath("$[?(@.action == 'ARCHIVAGE_CLIENT')].clientId").value(hasItem((int)id)));
  mvc.perform(delete("/api/admin/clients/1").with(admin).with(csrf())).andExpect(status().isConflict());
  mvc.perform(post("/api/admin/clients").with(admin).with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{malforme")).andExpect(status().isBadRequest());
  mvc.perform(get("/api/admin/audit").with(admin)).andExpect(jsonPath("$[?(@.action == 'REQUETE_INVALIDE')].resultat").value(hasItem("ECHEC")));
 }
}
