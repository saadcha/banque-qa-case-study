package com.banquefictive;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {
    Optional<Utilisateur> findByEmail(String email);
    java.util.List<Utilisateur> findByRoleOrderById(String role);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Utilisateur u where u.id = :id")
    Optional<Utilisateur> lockById(@org.springframework.data.repository.query.Param("id") Long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select u from Utilisateur u where u.email = :email")
    Optional<Utilisateur> lockByEmail(@org.springframework.data.repository.query.Param("email") String email);
}
