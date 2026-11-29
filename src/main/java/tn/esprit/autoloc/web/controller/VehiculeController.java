package tn.esprit.autoloc.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.service.IVehiculeService;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
@Tag(name = "Vehicule")
public class VehiculeController {
    private final IVehiculeService service;

    @GetMapping
    public List<Vehicule> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public Vehicule findById(@PathVariable("id") Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicule create(@RequestBody Vehicule value) { return service.create(value); }

    @PutMapping("/{id}")
    public Vehicule update(@PathVariable("id") Long id, @RequestBody Vehicule value) {
        return service.update(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") Long id) { service.deleteById(id); }

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public List<Vehicule> createAll(@RequestBody List<Vehicule> values) {
        return service.createAll(values);
    }

    @DeleteMapping(params = "idVehicule")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteByParam(@RequestParam("idVehicule") Long id) {
        service.deleteById(id);
    }
}
