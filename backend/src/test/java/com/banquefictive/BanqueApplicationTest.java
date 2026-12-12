package com.banquefictive;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
@SpringBootTest @AutoConfigureMockMvc
class BanqueApplicationTest {
    @Autowired MockMvc mvc;
    @Test void healthReturnsOk() throws Exception { mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ok")); }
    @Test void anonymousCannotSeeAccounts() throws Exception { mvc.perform(get("/api/accounts")).andExpect(status().isUnauthorized()); }
    @Test void clientSeesOnlyOwnAccounts() throws Exception {
        mvc.perform(get("/api/accounts").with(user("client.a@example.test").roles("CLIENT")))
          .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(2)).andExpect(jsonPath("$[0].solde").value("5000.00"));
    }
    @Test void clientCannotAccessAdmin() throws Exception { mvc.perform(get("/api/admin/accounts").with(user("client.a@example.test").roles("CLIENT"))).andExpect(status().isForbidden()); }
    @Test void loginRequiresCsrf() throws Exception { mvc.perform(post("/api/auth/login").param("username","client.a@example.test").param("password","DemoClient123!")).andExpect(status().isForbidden()); }
    @Test void validLogin() throws Exception { mvc.perform(post("/api/auth/login").with(csrf()).param("username","client.a@example.test").param("password","DemoClient123!")).andExpect(status().isNoContent()); }
    @Test void invalidLogin() throws Exception { mvc.perform(post("/api/auth/login").with(csrf()).param("username","client.a@example.test").param("password","incorrect")).andExpect(status().isUnauthorized()); }
}
