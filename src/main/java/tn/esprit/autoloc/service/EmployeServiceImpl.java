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
public class EmployeServiceImpl implements IEmployeService {
    private final IEmployeRepository repository;
    private final IAgenceRepository agenceRepository;

    @Override
    public Employe create(Employe value) {
        ServiceChecks.required(value, "Employe");
        ServiceChecks.newId(value.getIdEmploye());
        Employe target = new Employe();
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public Employe findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employe", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employe> findAll() {
        return repository.findAll();
    }

    @Override
    public Employe update(Long id, Employe value) {
        ServiceChecks.required(value, "Employe");
        ServiceChecks.matchingId(id, value.getIdEmploye());
        Employe target = findById(id);
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    private void copyValues(Employe value, Employe target) {
        ServiceChecks.required(value.getNom(), "nom");
        target.setNom(value.getNom());
        ServiceChecks.required(value.getPrenom(), "prenom");
        target.setPrenom(value.getPrenom());
        ServiceChecks.required(value.getRoleEmploye(), "roleEmploye");
        target.setRoleEmploye(value.getRoleEmploye());
        if (value.getAgence() == null) {
            target.setAgence(null);
        } else {
            Long relationId = value.getAgence().getIdAgence();
            ServiceChecks.required(relationId, "agence.idAgence");
            target.setAgence(agenceRepository.findById(relationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", relationId)));
        }
    }
}
