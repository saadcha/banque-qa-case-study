package com.banquefictive;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
class VirementService {
 private final UtilisateurRepository users; private final CompteRepository comptes; private final VirementRepository virements; private final AuditService audit;
 VirementService(UtilisateurRepository u,CompteRepository c,VirementRepository v,AuditService audit){users=u;comptes=c;virements=v;this.audit=audit;}
 record Demande(Long sourceId,Long destinationId,String montant) {}
 record Resultat(Long id,Long sourceId,Long destinationId,String montant,String date,String statut) {}
 private Resultat dto(Virement v){return new Resultat(v.id,v.source.getId(),v.destination.getId(),v.montant.toPlainString(),v.date.toString(),"EFFECTUE");}
 @Transactional
 Resultat effectuer(String email,String cle,Demande d){
  if(cle==null||cle.isBlank()||cle.length()>100||d==null||d.sourceId()==null||d.destinationId()==null||d.montant()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Données ou clé manquantes.");
  if(d.sourceId().equals(d.destinationId())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Les comptes doivent être différents.");
  if(!d.montant().matches("[0-9]{1,10}(\\.[0-9]{1,2})?")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Montant invalide.");
  BigDecimal montant=new BigDecimal(d.montant()).setScale(2);
  if(montant.signum()<=0||montant.compareTo(new BigDecimal("10000.00"))>0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Montant hors limites.");
  // Un verrou sur l'auteur sérialise les clés identiques ; les comptes sont verrouillés dans l'ordre des IDs.
  Utilisateur auteur=users.lockByEmail(email).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
  var precedent=virements.findByAuteurIdAndCle(auteur.id,cle);
  if(precedent.isPresent()) {Virement v=precedent.get(); if(!v.source.getId().equals(d.sourceId())||!v.destination.getId().equals(d.destinationId())||v.montant.compareTo(montant)!=0) throw new ResponseStatusException(HttpStatus.CONFLICT,"Clé déjà utilisée."); audit.succes(email,"VIREMENT_REJOUE",d.sourceId()); return dto(v);}
  Long first=Math.min(d.sourceId(),d.destinationId()), second=Math.max(d.sourceId(),d.destinationId());
  Compte a=comptes.lockById(first).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Compte invalide."));
  Compte b=comptes.lockById(second).orElseThrow(()->new ResponseStatusException(HttpStatus.BAD_REQUEST,"Compte invalide."));
  Compte source=a.id.equals(d.sourceId())?a:b, dest=a.id.equals(d.destinationId())?a:b;
  if(!source.proprietaire.getId().equals(auteur.id)) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Opération non autorisée.");
  if(!source.statut.equals("ACTIF")||!dest.statut.equals("ACTIF")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Compte indisponible.");
  if(source.solde.compareTo(montant)<0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Solde insuffisant.");
  source.solde=source.solde.subtract(montant);dest.solde=dest.solde.add(montant);
  var resultat=dto(virements.saveAndFlush(new Virement(auteur,source,dest,montant,cle)));
  audit.succes(email,"VIREMENT",source.id);
  return resultat;
 }
 @Transactional(readOnly=true) List<Resultat> historique(String email,Long id){
  comptes.findByIdAndProprietaireEmail(id,email).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Compte introuvable."));
  return virements.historique(id).stream().map(this::dto).toList();
 }
}
