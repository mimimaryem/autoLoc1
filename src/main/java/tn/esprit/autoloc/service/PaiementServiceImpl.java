package tn.esprit.autoloc.service;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.repository.IContratRepository;
import tn.esprit.autoloc.repository.IPaiementRepository;
import tn.esprit.autoloc.exception.ResourceNotFoundException;

@Service
@Transactional
@RequiredArgsConstructor
public class PaiementServiceImpl implements IPaiementService {
    private final IContratRepository contratRepository;
    private final IPaiementRepository paiementRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Paiement> findAll() { return paiementRepository.findAll(); }

    @Override
    @Transactional(readOnly = true)
    public Paiement findById(Long id) {
        return paiementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paiement", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Paiement> findByContrat(Long contratId) {
        return List.copyOf(contrat(contratId).getPaiements());
    }

    @Override
    public Paiement create(Long contratId, Paiement value) {
        ServiceChecks.required(value, "paiement");
        ServiceChecks.newId(value.getIdPaiement());
        Contrat parent = contrat(contratId);
        Paiement payment = new Paiement();
        PaymentValues.copy(value, payment);
        payment.setContrat(parent);
        parent.getPaiements().add(payment);
        // Le parent est deja gere : flush applique PERSIST a la nouvelle instance enfant.
        contratRepository.flush();
        return payment;
    }

    @Override
    public Paiement update(Long contratId, Long id, Paiement value) {
        ServiceChecks.required(value, "paiement");
        ServiceChecks.matchingId(id, value.getIdPaiement());
        Paiement payment = ownedPayment(contrat(contratId), id);
        PaymentValues.copy(value, payment);
        return payment;
    }

    @Override
    public void deleteById(Long contratId, Long id) {
        Contrat parent = contrat(contratId);
        Paiement payment = ownedPayment(parent, id);
        parent.getPaiements().remove(payment);
        payment.setContrat(null);
    }

    private Contrat contrat(Long id) {
        return contratRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    private Paiement ownedPayment(Contrat parent, Long id) {
        return parent.getPaiements().stream().filter(p -> id.equals(p.getIdPaiement()))
                .findFirst().orElseThrow(() -> new ResourceNotFoundException("Paiement du contrat", id));
    }
}
