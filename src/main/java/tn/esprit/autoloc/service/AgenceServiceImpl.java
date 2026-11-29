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
public class AgenceServiceImpl implements IAgenceService {
    private final IAgenceRepository repository;

    @Override
    public Agence create(Agence value) {
        ServiceChecks.required(value, "Agence");
        ServiceChecks.newId(value.getIdAgence());
        Agence target = new Agence();
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public Agence findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Agence> findAll() {
        return repository.findAll();
    }

    @Override
    public Agence update(Long id, Agence value) {
        ServiceChecks.required(value, "Agence");
        ServiceChecks.matchingId(id, value.getIdAgence());
        Agence target = findById(id);
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    private void copyValues(Agence value, Agence target) {
        ServiceChecks.required(value.getNom(), "nom");
        target.setNom(value.getNom());
        ServiceChecks.required(value.getVille(), "ville");
        target.setVille(value.getVille());
        ServiceChecks.required(value.getAdresse(), "adresse");
        target.setAdresse(value.getAdresse());
        ServiceChecks.required(value.getTelephone(), "telephone");
        target.setTelephone(value.getTelephone());
    }
}
