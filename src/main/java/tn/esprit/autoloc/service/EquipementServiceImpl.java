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
public class EquipementServiceImpl implements IEquipementService {
    private final IEquipementRepository repository;

    @Override
    public Equipement create(Equipement value) {
        ServiceChecks.required(value, "Equipement");
        ServiceChecks.newId(value.getIdEquipement());
        Equipement target = new Equipement();
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public Equipement findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Equipement", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Equipement> findAll() {
        return repository.findAll();
    }

    @Override
    public Equipement update(Long id, Equipement value) {
        ServiceChecks.required(value, "Equipement");
        ServiceChecks.matchingId(id, value.getIdEquipement());
        Equipement target = findById(id);
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    private void copyValues(Equipement value, Equipement target) {
        ServiceChecks.required(value.getLibelle(), "libelle");
        target.setLibelle(value.getLibelle());
    }
}
