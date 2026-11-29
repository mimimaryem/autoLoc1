package tn.esprit.autoloc.service;

import java.util.List;
import tn.esprit.autoloc.domain.Reservation;

public interface IReservationService {
    Reservation create(Reservation value);
    Reservation findById(Long id);
    List<Reservation> findAll();
    Reservation update(Long id, Reservation value);
    void deleteById(Long id);
}
