package com.banquefictive;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
class ApiController {
    private final CompteRepository comptes;
    private final VirementService virements;
    private final AuditService audit;
    ApiController(CompteRepository comptes, VirementService virements, AuditService audit) {this.comptes=comptes; this.virements=virements; this.audit=audit;}
    @GetMapping("/health") Map<String,String> health() {return Map.of("status","ok");}
    @GetMapping("/csrf") Map<String,String> csrf(CsrfToken token) {return Map.of("token",token.getToken(),"headerName",token.getHeaderName());}
    @GetMapping("/auth/me") Map<String,Object> me(Authentication auth) {
        return Map.of("email", auth.getName(), "roles", auth.getAuthorities().stream().map(Object::toString).toList());
    }
    @PostMapping("/transfers") VirementService.Resultat transfer(Principal principal, @RequestHeader(value="Idempotency-Key",required=false) String key, @RequestBody VirementService.Demande demande) {try {return virements.effectuer(principal.getName(),key,demande);} catch (RuntimeException ex) {audit.echec(principal.getName(),"VIREMENT",demande==null?null:demande.sourceId()); throw ex;}}
    @GetMapping("/accounts/{id}/transactions") List<VirementService.Resultat> history(Principal principal, @PathVariable Long id) {return virements.historique(principal.getName(),id);}
    record CompteDto(Long id, String nom, String statut, String solde, String devise) {}
    @GetMapping("/accounts") List<CompteDto> accounts(Principal principal) {
        return comptes.findByProprietaireEmailOrderById(principal.getName()).stream()
            .map(c -> new CompteDto(c.id,c.nom,c.statut,c.solde.toPlainString(),"MAD")).toList();
    }
}
