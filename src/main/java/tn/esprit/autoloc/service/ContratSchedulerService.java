package tn.esprit.autoloc.service;

import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.repository.IContratRepository;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContratSchedulerService {

    private final IContratRepository contratRepository;

    /**
     * Du lundi au vendredi a 7h00 : identifie les contrats arrivant a echeance sous 48 heures
     * (date de fin de la reservation comprise entre aujourd'hui et aujourd'hui + 2 jours).
     * Format cron Spring : seconde minute heure jourDuMois mois jourDeSemaine
     */
    @Scheduled(cron = "0 0 7 * * MON-FRI")
    @Transactional(readOnly = true)
    public List<Contrat> identifierContratsArrivantAEcheance() {
        LocalDate aujourdHui = LocalDate.now();
        LocalDate limite = aujourdHui.plusDays(2);

        List<Contrat> contrats = contratRepository.findContratsArrivantAEcheance(aujourdHui, limite);

        log.info("[Scheduler Contrat] {} contrat(s) arrivant a echeance d'ici le {}", contrats.size(), limite);
        contrats.forEach(c -> log.info("  -> Contrat #{} | reservation #{} | fin le {}",
                c.getIdContrat(), c.getReservation().getIdReservation(), c.getReservation().getDateFin()));
        return contrats;
    }
}
