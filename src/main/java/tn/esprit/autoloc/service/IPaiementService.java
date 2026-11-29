package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Paiement;

public interface IPaiementService {
    List<Paiement> findAll();
    Paiement findById(Long id);
    List<Paiement> findByContrat(Long contratId);
    Paiement create(Long contratId, Paiement paiement);
    Paiement update(Long contratId, Long id, Paiement paiement);
    void deleteById(Long contratId, Long id);
}
