package tn.esprit.autoloc.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;

public interface IReservationRepository extends JpaRepository<Reservation, Long> {
    @Query("select r from Reservation r where r.dateDebut = :debut and r.dateFin = :fin "
            + "and not exists (select c from Contrat c where c.reservation = r) order by r.idReservation")
    List<Reservation> findWithoutContrat(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);

    // Reservations dans un statut donne dont la date de fin est strictement anterieure a une date
    List<Reservation> findByStatutAndDateFinBefore(StatutReservation statut, LocalDate date);
}
