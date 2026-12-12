package com.banquefictive;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
class AdminService {
 private final CompteRepository comptes; private final VirementRepository virements; private final AuditRepository audit;
 AdminService(CompteRepository c,VirementRepository v,AuditRepository a){comptes=c;virements=v;audit=a;}
 record CompteAdmin(Long id,String proprietaire,String nom,String statut,String solde,String devise) {}
 record VirementAdmin(Long id,Long sourceId,Long destinationId,String montant,String date,String statut) {}
 record Evenement(Long id,String acteur,String action,Long compteId,String resultat,String date) {}
 record StatusRequest(String statut) {}
 @Transactional(readOnly=true) List<CompteAdmin> comptes() {return comptes.findAll().stream().map(c->new CompteAdmin(c.id,c.proprietaire.getEmail(),c.nom,c.statut,c.solde.toPlainString(),"MAD")).toList();}
 @Transactional(readOnly=true) List<VirementAdmin> virements() {return virements.findAll().stream().map(v->new VirementAdmin(v.id,v.source.getId(),v.destination.getId(),v.montant.toPlainString(),v.date.toString(),"EFFECTUE")).toList();}
 @Transactional(readOnly=true) List<Evenement> audit(){return audit.findAll().stream().map(e->new Evenement(e.id,e.acteur,e.action,e.compteId,e.resultat,e.date.toString())).toList();}
 @Transactional void modifierStatut(String acteur,Long id,StatusRequest demande){
   if(demande==null||!("ACTIF".equals(demande.statut())||"DESACTIVE".equals(demande.statut()))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Statut invalide.");
   Compte c=comptes.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Compte introuvable."));
   c.statut=demande.statut(); audit.save(new AuditEvent(acteur,"STATUT_"+demande.statut(),id,"SUCCES"));
 }
}
