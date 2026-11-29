package tn.esprit.autoloc.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Paiement;
import tn.esprit.autoloc.service.IPaiementService;

@RestController
@RequiredArgsConstructor
@Tag(name = "Paiement", description = "Les ecritures passent par le contrat parent")
public class PaiementController {
    private final IPaiementService service;

    @GetMapping("/paiements")
    public List<Paiement> findAll() { return service.findAll(); }

    @GetMapping("/paiements/{id}")
    public Paiement findById(@PathVariable("id") Long id) { return service.findById(id); }

    @GetMapping("/contrats/{contratId}/paiements")
    public List<Paiement> findByContrat(@PathVariable("contratId") Long contratId) {
        return service.findByContrat(contratId);
    }

    @PostMapping("/contrats/{contratId}/paiements")
    @ResponseStatus(HttpStatus.CREATED)
    public Paiement create(@PathVariable("contratId") Long contratId, @RequestBody Paiement value) {
        return service.create(contratId, value);
    }

    @PutMapping("/contrats/{contratId}/paiements/{id}")
    public Paiement update(@PathVariable("contratId") Long contratId,
                          @PathVariable("id") Long id, @RequestBody Paiement value) {
        return service.update(contratId, id, value);
    }

    @DeleteMapping("/contrats/{contratId}/paiements/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("contratId") Long contratId, @PathVariable("id") Long id) {
        service.deleteById(contratId, id);
    }
}
