package com.banquefictive;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
class SecurityConfig {
    @Bean PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }
    @Bean UserDetailsService users(UtilisateurRepository repo) {
        return email -> repo.findByEmail(email).map(u -> User.withUsername(u.email).password(u.motDePasseHash).roles(u.role).disabled(!u.actif).build())
            .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
    }
    @Bean DaoAuthenticationProvider authenticationProvider(UserDetailsService users, PasswordEncoder encoder) {
        var provider = new DaoAuthenticationProvider(); provider.setUserDetailsService(users); provider.setPasswordEncoder(encoder); return provider;
    }
    @Bean SecurityFilterChain security(HttpSecurity http, AuditService audit, UtilisateurRepository utilisateurs) throws Exception {
        http.addFilterAfter(new SessionActiveFilter(utilisateurs), org.springframework.security.web.authentication.AnonymousAuthenticationFilter.class)
          .csrf(csrf -> csrf.csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
          .authorizeHttpRequests(auth -> auth.requestMatchers("/api/health", "/api/csrf", "/api/auth/login").permitAll()
              .requestMatchers("/api/admin/**").hasRole("ADMIN").anyRequest().authenticated())
          .exceptionHandling(e -> e.authenticationEntryPoint((req,res,ex)->{audit.echec(null,"ACCES_NON_AUTHENTIFIE",null);res.sendError(HttpStatus.UNAUTHORIZED.value());})
              .accessDeniedHandler((req,res,ex)->{audit.echec(req.getUserPrincipal()==null?null:req.getUserPrincipal().getName(),"ACCES_REFUSE",null);res.sendError(403);}))
          .formLogin(form -> form.loginProcessingUrl("/api/auth/login")
              .successHandler((req,res,auth)->{audit.succes(auth.getName(),"CONNEXION",null);res.setStatus(204);})
              .failureHandler((req,res,ex)->{audit.echec(null,"CONNEXION",null);res.sendError(401);}))
          .logout(logout -> logout.logoutUrl("/api/auth/logout").logoutSuccessHandler((req,res,auth)->{audit.succes(auth==null?null:auth.getName(),"DECONNEXION",null);res.setStatus(204);}));
        return http.build();
    }
}
