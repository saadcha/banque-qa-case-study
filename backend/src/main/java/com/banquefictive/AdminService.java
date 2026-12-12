package com.banquefictive;
import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
@Service
class AdminService {
 private final CompteRepository comptes; private final VirementRepository virements; private final AuditRepository audit; private final UtilisateurRepository utilisateurs; private final PasswordEncoder encoder;
 AdminService(CompteRepository c,VirementRepository v,AuditRepository a,UtilisateurRepository utilisateurs,PasswordEncoder encoder){comptes=c;virements=v;audit=a;this.utilisateurs=utilisateurs;this.encoder=encoder;}
 record CompteAdmin(Long id,String proprietaire,String nom,String statut,String solde,String devise) {}
 record VirementAdmin(Long id,Long sourceId,Long destinationId,String montant,String date,String statut) {}
 record Evenement(Long id,String acteur,String action,Long compteId,String resultat,String date) {}
 record StatusRequest(String statut) {}
 record ClientDto(Long id,String nom,String email) {}
 record NouveauClient(String nom,String email,String motDePasse) {}
 @Transactional(readOnly=true) List<ClientDto> clients(){return utilisateurs.findByRoleOrderById("CLIENT").stream().map(u->new ClientDto(u.id,u.nomComplet,u.email)).toList();}
 @Transactional ClientDto creerClient(String acteur,NouveauClient demande){
   if(demande==null||demande.nom()==null||demande.email()==null||demande.motDePasse()==null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Champs manquants.");
   String nom=demande.nom().strip(), email=demande.email().strip().toLowerCase(Locale.ROOT), mdp=demande.motDePasse();
   if(nom.isBlank()||nom.length()>120||email.length()>255||!email.matches("[a-z0-9._%+\\-]+@[a-z0-9.\\-]+\\.test")||mdp.length()<12||mdp.getBytes(StandardCharsets.UTF_8).length>72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Données invalides : e-mail .test et mot de passe de 12 caractères minimum requis.");
   if(utilisateurs.findByEmail(email).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Client déjà existant.");
   var client=new Utilisateur(email,encoder.encode(mdp),"CLIENT");client.nomComplet=nom;utilisateurs.saveAndFlush(client);
   comptes.save(new Compte(client,"Compte principal","ACTIF","0.00"));
   audit.save(new AuditEvent(acteur,"CREATION_CLIENT",null,"SUCCES"));
   return new ClientDto(client.id,client.nomComplet,client.email);
 }
 @Transactional(readOnly=true) List<CompteAdmin> comptes() {return comptes.findAll().stream().map(c->new CompteAdmin(c.id,c.proprietaire.getEmail(),c.nom,c.statut,c.solde.toPlainString(),"MAD")).toList();}
 @Transactional(readOnly=true) List<VirementAdmin> virements() {return virements.findAll().stream().map(v->new VirementAdmin(v.id,v.source.getId(),v.destination.getId(),v.montant.toPlainString(),v.date.toString(),"EFFECTUE")).toList();}
 @Transactional(readOnly=true) List<Evenement> audit(){return audit.findAll().stream().map(e->new Evenement(e.id,e.acteur,e.action,e.compteId,e.resultat,e.date.toString())).toList();}
 @Transactional void modifierStatut(String acteur,Long id,StatusRequest demande){
   if(demande==null||!("ACTIF".equals(demande.statut())||"DESACTIVE".equals(demande.statut()))) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Statut invalide.");
   Compte c=comptes.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Compte introuvable."));
   c.statut=demande.statut(); audit.save(new AuditEvent(acteur,"STATUT_"+demande.statut(),id,"SUCCES"));
 }
}
