package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Contrat;

public interface IContratRepository extends JpaRepository<Contrat, Long> {
    Optional<Contrat> findFirstByDateSignatureAndReservationIsNull(LocalDate dateSignature);

    // Contrats valides dont la reservation se termine entre deux dates (incluses)
    @Query("select c from Contrat c join fetch c.reservation r "
            + "where c.valide = true and r.statut = tn.esprit.autoloc.domain.StatutReservation.CONFIRMEE "
            + "and r.dateFin between :debut and :fin order by r.dateFin")
    List<Contrat> findContratsArrivantAEcheance(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
