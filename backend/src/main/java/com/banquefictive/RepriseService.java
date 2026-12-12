package com.banquefictive;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
class RepriseService {
 private final UtilisateurRepository users; private final DemandeEnAttenteRepository demandes; private final CompteRepository comptes; private final VirementService virements; private final AuditService audit;
 RepriseService(UtilisateurRepository users,DemandeEnAttenteRepository demandes,CompteRepository comptes,VirementService virements,AuditService audit){this.users=users;this.demandes=demandes;this.comptes=comptes;this.virements=virements;this.audit=audit;}
 record Vue(Long id,Long sourceId,Long destinationId,String montant,String statut,Long virementId) {}
 private Vue vue(DemandeEnAttente d){return new Vue(d.id,d.sourceId,d.destinationId,d.montant,d.statut,d.virementId);}
 private Utilisateur lock(String email){return users.lockByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));}
 private DemandeEnAttente require(Utilisateur u,Long id){return demandes.findByAuteurId(u.id).filter(d->d.id.equals(id)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Demande introuvable."));}
 @Transactional(readOnly=true) Vue consulter(String email){var u=users.findByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));return demandes.findByAuteurId(u.id).map(this::vue).orElse(null);}
 @Transactional Vue preparer(String email,VirementService.Demande d){
  if(d==null||d.sourceId()==null||d.destinationId()==null||d.sourceId().equals(d.destinationId())||d.montant()==null||!d.montant().matches("[0-9]{1,10}(\\.[0-9]{1,2})?")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Demande invalide.");
  BigDecimal m=new BigDecimal(d.montant());if(m.signum()<=0||m.compareTo(new BigDecimal("10000"))>0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Montant invalide.");
  Utilisateur u=lock(email);
  var deja=demandes.findByAuteurId(u.id);
  if(deja.isPresent()) {var v=deja.get();if(v.sourceId.equals(d.sourceId())&&v.destinationId.equals(d.destinationId())&&new BigDecimal(v.montant).compareTo(m)==0)return vue(v);throw new ResponseStatusException(HttpStatus.CONFLICT,"Une demande existe déjà.");}
  comptes.findByIdAndProprietaireEmail(d.sourceId(),email).orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN));
  var result=vue(demandes.saveAndFlush(new DemandeEnAttente(u,d)));audit.succes(email,"PREPARATION_VIREMENT",d.sourceId());return result;
 }
 @Transactional Vue executer(String email,Long id){
  Utilisateur u=lock(email);DemandeEnAttente d=require(u,id);
  if(d.statut.equals("EFFECTUE"))return vue(d);
  VirementService.Resultat r=virements.effectuer(email,d.cle,new VirementService.Demande(d.sourceId,d.destinationId,d.montant));
  d.statut="EFFECTUE";d.virementId=r.id();return vue(d);
 }
 @Transactional void supprimer(String email,Long id,String statutAttendu){Utilisateur u=lock(email);var d=require(u,id);if(!d.statut.equals(statutAttendu))throw new ResponseStatusException(HttpStatus.CONFLICT,"Statut modifié, actualisez la demande.");demandes.delete(d);audit.succes(email,"CLOTURE_DEMANDE",d.sourceId);}
}
