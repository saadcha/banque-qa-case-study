package com.banquefictive;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/admin")
class AdminController {
 private final AdminService admin;
 private final AuditService audit;
 AdminController(AdminService admin,AuditService audit){this.admin=admin;this.audit=audit;}
 @GetMapping("/clients") List<AdminService.ClientDto> clients(){return admin.clients();}
 @PostMapping("/clients") @ResponseStatus(HttpStatus.CREATED)
 AdminService.ClientDto creer(Principal p,@RequestBody AdminService.NouveauClient client){
  try{return admin.creerClient(p.getName(),client);}
  catch(org.springframework.dao.DataIntegrityViolationException ex){audit.echec(p.getName(),"CREATION_CLIENT",null);throw new org.springframework.web.server.ResponseStatusException(HttpStatus.CONFLICT,"Client déjà existant.");}
  catch(RuntimeException ex){audit.echec(p.getName(),"CREATION_CLIENT",null);throw ex;}
 }
 @GetMapping("/accounts") List<AdminService.CompteAdmin> accounts(){return admin.comptes();}
 @GetMapping("/transfers") List<AdminService.VirementAdmin> transfers(){return admin.virements();}
 @GetMapping("/audit") List<AdminService.Evenement> audit(){return admin.audit();}
 @PatchMapping("/accounts/{id}/status") @ResponseStatus(HttpStatus.NO_CONTENT)
 void updateStatus(Principal principal,@PathVariable Long id,@RequestBody AdminService.StatusRequest status){try {admin.modifierStatut(principal.getName(),id,status);} catch (RuntimeException ex){audit.echec(principal.getName(),"CHANGEMENT_STATUT",id);throw ex;}}
}
