package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Client;

public interface IClientService {
    Client create(Client value);
    Client findById(Long id);
    List<Client> findAll();
    Client update(Long id, Client value);
    void deleteById(Long id);
    List<Client> createAll(List<Client> values);
}
