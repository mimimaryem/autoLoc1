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
public class MaintenanceServiceImpl implements IMaintenanceService {
    private final IMaintenanceRepository repository;
    private final IVehiculeRepository vehiculeRepository;

    @Override
    public Maintenance create(Maintenance value) {
        ServiceChecks.required(value, "Maintenance");
        ServiceChecks.newId(value.getIdMaintenance());
        Maintenance target = new Maintenance();
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public Maintenance findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Maintenance> findAll() {
        return repository.findAll();
    }

    @Override
    public Maintenance update(Long id, Maintenance value) {
        ServiceChecks.required(value, "Maintenance");
        ServiceChecks.matchingId(id, value.getIdMaintenance());
        Maintenance target = findById(id);
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    private void copyValues(Maintenance value, Maintenance target) {
        ServiceChecks.required(value.getDateDebut(), "dateDebut");
        target.setDateDebut(value.getDateDebut());
        ServiceChecks.required(value.getDateFin(), "dateFin");
        target.setDateFin(value.getDateFin());
        target.setDescription(value.getDescription());
        ServiceChecks.dates(value.getDateDebut(), value.getDateFin());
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
