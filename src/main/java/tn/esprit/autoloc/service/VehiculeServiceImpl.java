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
public class VehiculeServiceImpl implements IVehiculeService {
    private final IVehiculeRepository repository;
    private final IAgenceRepository agenceRepository;
    private final IEquipementRepository equipementRepository;

    @Override
    public Vehicule create(Vehicule value) {
        ServiceChecks.required(value, "Vehicule");
        ServiceChecks.newId(value.getIdVehicule());
        Vehicule target = new Vehicule();
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public Vehicule findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicule", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Vehicule> findAll() {
        return repository.findAll();
    }

    @Override
    public Vehicule update(Long id, Vehicule value) {
        ServiceChecks.required(value, "Vehicule");
        ServiceChecks.matchingId(id, value.getIdVehicule());
        Vehicule target = findById(id);
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    @Override
    public List<Vehicule> createAll(List<Vehicule> values) {
        ServiceChecks.required(values, "liste");
        return values.stream().map(this::create).toList();
    }

    private void copyValues(Vehicule value, Vehicule target) {
        ServiceChecks.required(value.getImmatriculation(), "immatriculation");
        target.setImmatriculation(value.getImmatriculation());
        ServiceChecks.required(value.getMarque(), "marque");
        target.setMarque(value.getMarque());
        ServiceChecks.required(value.getModele(), "modele");
        target.setModele(value.getModele());
        ServiceChecks.required(value.getCategorie(), "categorie");
        target.setCategorie(value.getCategorie());
        ServiceChecks.required(value.getTarifJournalier(), "tarifJournalier");
        ServiceChecks.nonNegative(value.getTarifJournalier(), "tarifJournalier");
        target.setTarifJournalier(value.getTarifJournalier());
        ServiceChecks.required(value.getStatut(), "statut");
        target.setStatut(value.getStatut());
        if (value.getAgence() == null) {
            target.setAgence(null);
        } else {
            Long relationId = value.getAgence().getIdAgence();
            ServiceChecks.required(relationId, "agence.idAgence");
            target.setAgence(agenceRepository.findById(relationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", relationId)));
        }
        java.util.Set<Equipement> equipements = new java.util.HashSet<>();
        ServiceChecks.required(value.getEquipements(), "equipements");
        for (Equipement equipement : value.getEquipements()) {
            ServiceChecks.required(equipement, "equipement");
            Long equipmentId = equipement.getIdEquipement();
            ServiceChecks.required(equipmentId, "equipement.idEquipement");
            equipements.add(equipementRepository.findById(equipmentId)
                    .orElseThrow(() -> new ResourceNotFoundException("Equipement", equipmentId)));
        }
        target.setEquipements(equipements);
    }
}
