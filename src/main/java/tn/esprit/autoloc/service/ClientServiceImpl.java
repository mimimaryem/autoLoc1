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
public class ClientServiceImpl implements IClientService {
    private final IClientRepository repository;

    @Override
    public Client create(Client value) {
        ServiceChecks.required(value, "Client");
        ServiceChecks.newId(value.getIdClient());
        Client target = new Client();
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public Client findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Client> findAll() {
        return repository.findAll();
    }

    @Override
    public Client update(Long id, Client value) {
        ServiceChecks.required(value, "Client");
        ServiceChecks.matchingId(id, value.getIdClient());
        Client target = findById(id);
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    @Override
    public List<Client> createAll(List<Client> values) {
        ServiceChecks.required(values, "liste");
        return values.stream().map(this::create).toList();
    }

    private void copyValues(Client value, Client target) {
        ServiceChecks.required(value.getNom(), "nom");
        target.setNom(value.getNom());
        ServiceChecks.required(value.getPrenom(), "prenom");
        target.setPrenom(value.getPrenom());
        ServiceChecks.required(value.getEmail(), "email");
        target.setEmail(value.getEmail());
        ServiceChecks.required(value.getTelephone(), "telephone");
        target.setTelephone(value.getTelephone());
        ServiceChecks.required(value.getNumeroPermis(), "numeroPermis");
        target.setNumeroPermis(value.getNumeroPermis());
        ServiceChecks.required(value.getDateInscription(), "dateInscription");
        target.setDateInscription(value.getDateInscription());
    }
}
