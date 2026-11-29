package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Employe;

public interface IEmployeService {
    Employe create(Employe value);
    Employe findById(Long id);
    List<Employe> findAll();
    Employe update(Long id, Employe value);
    void deleteById(Long id);
}
