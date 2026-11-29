package tn.esprit.autoloc.service;

import java.math.BigDecimal;
import java.time.LocalDate;

final class ServiceChecks {
    private ServiceChecks() { }

    static void newId(Long id) {
        if (id != null) throw new IllegalArgumentException("Une creation ne doit pas contenir d'identifiant");
    }

    static void matchingId(Long id, Long bodyId) {
        if (bodyId != null && !bodyId.equals(id))
            throw new IllegalArgumentException("Les identifiants du chemin et du corps different");
    }

    static void required(Object value, String field) {
        if (value == null || (value instanceof String text && text.isBlank()))
            throw new IllegalArgumentException(field + " est obligatoire");
    }

    static void nonNegative(BigDecimal value, String field) {
        required(value, field);
        if (value.signum() < 0) throw new IllegalArgumentException(field + " doit etre positif ou nul");
    }

    static void dates(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) throw new IllegalArgumentException("dateFin doit suivre dateDebut");
    }
}
