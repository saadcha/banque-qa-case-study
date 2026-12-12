package com.banquefictive;
import java.util.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
interface VirementRepository extends JpaRepository<Virement,Long> {
 Optional<Virement> findByAuteurIdAndCle(Long auteurId,String cle);
 @Query("select v from Virement v where v.source.id = :id or v.destination.id = :id order by v.date desc, v.id desc")
 List<Virement> historique(@Param("id") Long id);
}
