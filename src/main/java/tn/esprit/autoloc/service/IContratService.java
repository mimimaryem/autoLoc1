package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Contrat;

public interface IContratService {
    Contrat create(Contrat value);
    Contrat findById(Long id);
    List<Contrat> findAll();
    Contrat update(Long id, Contrat value);
    void deleteById(Long id);
}
