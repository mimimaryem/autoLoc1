package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Equipement;

public interface IEquipementService {
    Equipement create(Equipement value);
    Equipement findById(Long id);
    List<Equipement> findAll();
    Equipement update(Long id, Equipement value);
    void deleteById(Long id);
}
