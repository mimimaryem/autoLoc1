package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Paiement;

final class PaymentValues {
    private PaymentValues() { }

    static void copy(Paiement source, Paiement target) {
        ServiceChecks.nonNegative(source.getMontant(), "montant");
        ServiceChecks.required(source.getDatePaiement(), "datePaiement");
        ServiceChecks.required(source.getModePaiement(), "modePaiement");
        target.setMontant(source.getMontant());
        target.setDatePaiement(source.getDatePaiement());
        target.setModePaiement(source.getModePaiement());
    }
}
