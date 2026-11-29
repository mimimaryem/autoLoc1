package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.*;

final class DtoMapper {
    private DtoMapper() { }

    static ReservationResponseDTO toDto(Reservation r) {
        Client c = r.getClient();
        return new ReservationResponseDTO(r.getIdReservation(), r.getDateDebut(), r.getDateFin(), r.getStatut(),
                c == null ? null : c.getIdClient(),
                c == null ? null : c.getNom(),
                c == null ? null : c.getPrenom(),
                r.getVehicule() == null ? null : r.getVehicule().getIdVehicule(),
                r.getContrat() == null ? null : r.getContrat().getIdContrat());
    }

    static VehiculeDTO toDto(Vehicule v) {
        List<String> equipements = v.getEquipements().stream().map(Equipement::getLibelle).sorted().toList();
        List<String> maintenances = v.getMaintenances().stream().map(Maintenance::getDescription).toList();
        return new VehiculeDTO(v.getIdVehicule(), v.getImmatriculation(), v.getMarque(), v.getModele(),
                v.getCategorie(), v.getTarifJournalier(), v.getStatut(),
                v.getAgence() == null ? null : v.getAgence().getIdAgence(), equipements, maintenances);
    }

    static ContratDTO toDto(Contrat c) {
        return new ContratDTO(c.getIdContrat(), c.getDateSignature(), c.getMontantTotal(), c.isValide(),
                c.getReservation() == null ? null : c.getReservation().getIdReservation());
    }
}
