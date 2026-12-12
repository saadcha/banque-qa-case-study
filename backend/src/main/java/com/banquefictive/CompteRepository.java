package com.banquefictive;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
interface CompteRepository extends JpaRepository<Compte, Long> {
    List<Compte> findByProprietaireEmailOrderById(String email);
    List<Compte> findByProprietaireIdOrderById(Long id);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select c from Compte c where c.id = :id")
    java.util.Optional<Compte> lockById(@org.springframework.data.repository.query.Param("id") Long id);
    java.util.Optional<Compte> findByIdAndProprietaireEmail(Long id, String email);
}
