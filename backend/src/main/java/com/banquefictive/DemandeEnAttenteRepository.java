package com.banquefictive;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
interface DemandeEnAttenteRepository extends JpaRepository<DemandeEnAttente,Long> {
 Optional<DemandeEnAttente> findByAuteurId(Long id);
}
