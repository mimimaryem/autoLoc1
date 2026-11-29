package tn.esprit.autoloc.dto;

import java.math.BigDecimal;
import java.time.LocalDate;


public record ReservationWithContratRequestDTO(
        LocalDate dateDebut,
        LocalDate dateFin,
        Long idClient,
        Long idVehicule,
        LocalDate dateSignature,
        BigDecimal montantTotal) {
}
