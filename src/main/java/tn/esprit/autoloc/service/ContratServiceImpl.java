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
public class ContratServiceImpl implements IContratService {
    private final IContratRepository repository;
    private final IReservationRepository reservationRepository;

    @Override
    public Contrat create(Contrat value) {
        ServiceChecks.required(value, "Contrat");
        ServiceChecks.newId(value.getIdContrat());
        Contrat target = new Contrat();
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    @Transactional(readOnly = true)
    public Contrat findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Contrat> findAll() {
        return repository.findAll();
    }

    @Override
    public Contrat update(Long id, Contrat value) {
        ServiceChecks.required(value, "Contrat");
        ServiceChecks.matchingId(id, value.getIdContrat());
        Contrat target = findById(id);
        copyValues(value, target);
        return repository.save(target);
    }

    @Override
    public void deleteById(Long id) {
        repository.delete(findById(id));
    }

    private void copyValues(Contrat value, Contrat target) {
        ServiceChecks.required(value.getDateSignature(), "dateSignature");
        target.setDateSignature(value.getDateSignature());
        ServiceChecks.required(value.getMontantTotal(), "montantTotal");
        ServiceChecks.nonNegative(value.getMontantTotal(), "montantTotal");
        target.setMontantTotal(value.getMontantTotal());
        target.setValide(value.isValide());
        if (value.getReservation() == null) {
            target.setReservation(null);
        } else {
            Long relationId = value.getReservation().getIdReservation();
            ServiceChecks.required(relationId, "reservation.idReservation");
            target.setReservation(reservationRepository.findById(relationId)
                    .orElseThrow(() -> new ResourceNotFoundException("Reservation", relationId)));
        }
        ServiceChecks.required(value.getPaiements(), "paiements");
        java.util.Set<Long> retained = new java.util.HashSet<>();
        List<Paiement> additions = new java.util.ArrayList<>();
        for (Paiement incoming : value.getPaiements()) {
            ServiceChecks.required(incoming, "paiement");
            Paiement payment;
            if (incoming.getIdPaiement() == null) {
                payment = new Paiement();
                additions.add(payment);
            } else {
                if (!retained.add(incoming.getIdPaiement()))
                    throw new IllegalArgumentException("Paiement duplique");
                payment = target.getPaiements().stream()
                        .filter(p -> incoming.getIdPaiement().equals(p.getIdPaiement()))
                        .findFirst().orElseThrow(() -> new IllegalArgumentException(
                                "Le paiement ne fait pas partie de ce contrat"));
            }
            PaymentValues.copy(incoming, payment);
            payment.setContrat(target);
        }
        target.getPaiements().removeIf(p -> !retained.contains(p.getIdPaiement()));
        target.getPaiements().addAll(additions);
    }
}
