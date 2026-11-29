package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Reservation;
import tn.esprit.autoloc.domain.StatutReservation;
import tn.esprit.autoloc.domain.StatutVehicule;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.repository.IReservationRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class VehiculeSchedulerService {

    private final IReservationRepository reservationRepository;

    /**
     * Tous les jours a 1h00 : pour chaque location confirmee dont la date de fin est passee,
     * cloture la reservation (TERMINEE) et remet le vehicule a DISPONIBLE.
     */
    @Scheduled(cron = "0 0 1 * * *")
    @Transactional
    public void cloturerLocationsTerminees() {
        LocalDate aujourdHui = LocalDate.now();
        List<Reservation> terminees =
                reservationRepository.findByStatutAndDateFinBefore(StatutReservation.CONFIRMEE, aujourdHui);

        for (Reservation reservation : terminees) {
            reservation.setStatut(StatutReservation.TERMINEE);

            Vehicule vehicule = reservation.getVehicule();
            if (vehicule != null && vehicule.getStatut() == StatutVehicule.LOUE) {
                vehicule.setStatut(StatutVehicule.DISPONIBLE);
            }
            log.info("[Scheduler Vehicule] Reservation #{} TERMINEE, vehicule {} DISPONIBLE",
                    reservation.getIdReservation(),
                    vehicule != null ? vehicule.getImmatriculation() : "-");
        }
        // Entites managees dans la transaction : les modifications sont persistees au commit (dirty checking)
        log.info("[Scheduler Vehicule] {} location(s) cloturee(s)", terminees.size());
    }
}
