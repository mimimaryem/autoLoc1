package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Agence;

public interface IAgenceService {
    Agence create(Agence value);
    Agence findById(Long id);
    List<Agence> findAll();
    Agence update(Long id, Agence value);
    void deleteById(Long id);
}
