package com.banquefictive;
import java.io.IOException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
final class SessionActiveFilter extends OncePerRequestFilter {
 private final UtilisateurRepository users;
 SessionActiveFilter(UtilisateurRepository users){this.users=users;}
 @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException,IOException {
  var auth=SecurityContextHolder.getContext().getAuthentication();
  if(auth!=null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken)
    && users.findByEmail(auth.getName()).filter(u->u.actif).isEmpty()) {
    var session=request.getSession(false);if(session!=null)session.invalidate();SecurityContextHolder.clearContext();response.sendError(401);return;
  }
  chain.doFilter(request,response);
 }
}
