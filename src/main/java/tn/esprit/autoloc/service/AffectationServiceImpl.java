package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.dto.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;
import tn.esprit.autoloc.repository.*;

@Service
@Transactional
@RequiredArgsConstructor
public class AffectationServiceImpl implements IAffectationService {
    private final IReservationRepository reservationRepository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;
    private final IEquipementRepository equipementRepository;
    private final IMaintenanceRepository maintenanceRepository;
    private final IContratRepository contratRepository;

    @Override
    public ReservationResponseDTO affecterReservationAClient(Long idReservation, String nom, String prenom) {
        ServiceChecks.required(idReservation, "idReservation");
        ServiceChecks.required(nom, "nom");
        ServiceChecks.required(prenom, "prenom");
        Reservation reservation = reservationRepository.findById(idReservation)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", idReservation));
        List<Client> clients = clientRepository.findByNomAndPrenom(nom, prenom);
        if (clients.isEmpty())
            throw new ResourceNotFoundException("Client introuvable : " + nom + " " + prenom);
        if (clients.size() > 1)
            throw new IllegalArgumentException("Plusieurs clients portent le nom " + nom + " " + prenom);
        reservation.setClient(clients.get(0));
        return DtoMapper.toDto(reservationRepository.save(reservation));
    }

    @Override
    public VehiculeDTO affecterVehiculeAEquipement(Long idVehicule, Long idEquipement) {
        ServiceChecks.required(idVehicule, "idVehicule");
        ServiceChecks.required(idEquipement, "idEquipement");
        Vehicule vehicule = vehiculeRepository.findById(idVehicule)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", idVehicule));
        Equipement equipement = equipementRepository.findById(idEquipement)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", idEquipement));
        vehicule.getEquipements().add(equipement);
        return DtoMapper.toDto(vehiculeRepository.save(vehicule));
    }

    @Override
    public VehiculeDTO affecterMaintenanceAvehicule(String description, String immatriculation) {
        ServiceChecks.required(description, "description");
        ServiceChecks.required(immatriculation, "immatriculation");
        Vehicule vehicule = vehiculeRepository.findByImmatriculation(immatriculation)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule introuvable : " + immatriculation));
        Maintenance maintenance = maintenanceRepository.findFirstByDescriptionAndVehiculeIsNull(description)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune maintenance non affectee avec la description : " + description));
        maintenance.setVehicule(vehicule);
        vehicule.getMaintenances().add(maintenance);
        maintenanceRepository.save(maintenance);
        return DtoMapper.toDto(vehicule);
    }

    @Override
    public ContratDTO affecterContratAReservation(LocalDate dateSignature, LocalDate dateDebut, LocalDate dateFin) {
        ServiceChecks.required(dateSignature, "dateSignature");
        ServiceChecks.required(dateDebut, "dateDebut");
        ServiceChecks.required(dateFin, "dateFin");
        Contrat contrat = contratRepository.findFirstByDateSignatureAndReservationIsNull(dateSignature)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucun contrat non affecte signe le " + dateSignature));
        Reservation reservation = reservationRepository.findWithoutContrat(dateDebut, dateFin).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Aucune reservation sans contrat du " + dateDebut + " au " + dateFin));
        contrat.setReservation(reservation);
        reservation.setContrat(contrat);
        return DtoMapper.toDto(contratRepository.save(contrat));
    }

    @Override
    public ReservationResponseDTO creerReservationEtContratAssocie(ReservationWithContratRequestDTO request) {
        ServiceChecks.required(request, "requete");
        ServiceChecks.required(request.dateDebut(), "dateDebut");
        ServiceChecks.required(request.dateFin(), "dateFin");
        ServiceChecks.dates(request.dateDebut(), request.dateFin());
        ServiceChecks.required(request.idClient(), "idClient");
        ServiceChecks.required(request.idVehicule(), "idVehicule");
        Client client = clientRepository.findById(request.idClient())
                .orElseThrow(() -> new ResourceNotFoundException("Client", request.idClient()));
        Vehicule vehicule = vehiculeRepository.findById(request.idVehicule())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", request.idVehicule()));

        BigDecimal montant = request.montantTotal();
        if (montant == null) {
            long jours = Math.max(1, ChronoUnit.DAYS.between(request.dateDebut(), request.dateFin()));
            montant = vehicule.getTarifJournalier().multiply(BigDecimal.valueOf(jours));
        }
        ServiceChecks.nonNegative(montant, "montantTotal");

        Reservation reservation = new Reservation();
        reservation.setDateDebut(request.dateDebut());
        reservation.setDateFin(request.dateFin());
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        reservation.setClient(client);
        reservation.setVehicule(vehicule);
        reservation = reservationRepository.save(reservation);

        Contrat contrat = new Contrat();
        contrat.setDateSignature(request.dateSignature() != null ? request.dateSignature() : LocalDate.now());
        contrat.setMontantTotal(montant);
        contrat.setValide(true);
        contrat.setReservation(reservation);
        contratRepository.save(contrat);
        reservation.setContrat(contrat);
        return DtoMapper.toDto(reservation);
    }
}
