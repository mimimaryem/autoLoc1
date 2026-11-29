package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.*;
import tn.esprit.autoloc.repository.*;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class ReservationServiceImpl implements IReservationService {
    private final IReservationRepository repository;
    private final IClientRepository clientRepository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    public Reservation create(Reservation value) {
        ServiceChecks.required(value, "Reservation");
        ServiceChecks.newId(value.getIdReservation());
        Reservation target = new Reservation();
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public Reservation findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> findAll() {
        return repository.findAll();
    }

    @Override
    public Reservation update(Long id, Reservation value) {
        ServiceChecks.required(value, "Reservation");
        ServiceChecks.matchingId(id, value.getIdReservation());
        Reservation target = findById(id);
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    private void copyValues(Reservation value, Reservation target) {
        ServiceChecks.required(value.getDateDebut(), "dateDebut");
        target.setDateDebut(value.getDateDebut());
        ServiceChecks.required(value.getDateFin(), "dateFin");
        target.setDateFin(value.getDateFin());
        ServiceChecks.required(value.getStatut(), "statut");
        target.setStatut(value.getStatut());
        ServiceChecks.dates(value.getDateDebut(), value.getDateFin());
        if (value.getClient() == null) {
            target.setClient(null);
        } else {
            Long relationId = value.getClient().getIdClient();
            ServiceChecks.required(relationId, "client.idClient");
            target.setClient(clientRepository.findById(relationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Client", relationId)));
        }
        if (value.getVehicule() == null) {
            target.setVehicule(null);
        } else {
            Long relationId = value.getVehicule().getIdVehicule();
            ServiceChecks.required(relationId, "vehicule.idVehicule");
            target.setVehicule(vehiculeRepository.findById(relationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Vehicule", relationId)));
        }
    }
}
