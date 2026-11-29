package tn.esprit.autoloc.web.controller;

import java.time.LocalDate;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.service.IAffectationService;

@RestController
@RequestMapping("/affectations")
@RequiredArgsConstructor
@Tag(name = "Affectation")
public class AffectationController {
    private final IAffectationService service;

    @PutMapping("/reservations/{idReservation}/client")
    public ReservationResponseDTO affecterReservationAClient(@PathVariable("idReservation") Long idReservation,
                                                             @RequestParam("nom") String nom,
                                                             @RequestParam("prenom") String prenom) {
        return service.affecterReservationAClient(idReservation, nom, prenom);
    }

    @PutMapping("/vehicules/{idVehicule}/equipements/{idEquipement}")
    public VehiculeDTO affecterVehiculeAEquipement(@PathVariable("idVehicule") Long idVehicule,
                                                   @PathVariable("idEquipement") Long idEquipement) {
        return service.affecterVehiculeAEquipement(idVehicule, idEquipement);
    }

    @PutMapping("/vehicules/maintenance")
    public VehiculeDTO affecterMaintenanceAvehicule(@RequestParam("description") String description,
                                                    @RequestParam("immatriculation") String immatriculation) {
        return service.affecterMaintenanceAvehicule(description, immatriculation);
    }

    @PutMapping("/contrats/reservation")
    public ContratDTO affecterContratAReservation(
            @RequestParam("dateSignature") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam("dateDebut") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateDebut,
            @RequestParam("dateFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return service.affecterContratAReservation(dateSignature, dateDebut, dateFin);
    }

    @PostMapping("/reservations-avec-contrat")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponseDTO creerReservationEtContratAssocie(
            @RequestBody ReservationWithContratRequestDTO requestDTO) {
        return service.creerReservationEtContratAssocie(requestDTO);
    }
}
