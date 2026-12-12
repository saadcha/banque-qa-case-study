package com.banquefictive;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/transfers/pending")
class RepriseController {
 private final RepriseService reprise;private final AuditService audit;
 RepriseController(RepriseService r,AuditService a){reprise=r;audit=a;}
 @GetMapping ResponseEntity<RepriseService.Vue> consulter(Principal p){var v=reprise.consulter(p.getName());return v==null?ResponseEntity.noContent().build():ResponseEntity.ok(v);}
 @PostMapping RepriseService.Vue preparer(Principal p,@RequestBody VirementService.Demande d){return reprise.preparer(p.getName(),d);}
 @PostMapping("/{id}/execute") RepriseService.Vue executer(Principal p,@PathVariable Long id){try{return reprise.executer(p.getName(),id);}catch(RuntimeException ex){audit.echec(p.getName(),"VIREMENT",null);throw ex;}}
 @DeleteMapping("/{id}") ResponseEntity<Void> supprimer(Principal p,@PathVariable Long id,@RequestParam String statut){reprise.supprimer(p.getName(),id,statut);return ResponseEntity.noContent().build();}
}
