package com.banquefictive;
import java.util.Map;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
@RestControllerAdvice
class ApiErrors {
 private final AuditService audit;
 ApiErrors(AuditService audit){this.audit=audit;}
 @ExceptionHandler(HttpMessageNotReadableException.class)
 ResponseEntity<Map<String,String>> invalidBody(HttpServletRequest request){
  String path=request.getRequestURI();
  if(path.startsWith("/api/admin/")||path.startsWith("/api/transfers"))audit.echec(request.getUserPrincipal()==null?null:request.getUserPrincipal().getName(),"REQUETE_INVALIDE",null);
  return ResponseEntity.badRequest().body(Map.of("erreur","Requête invalide."));
 }
}
