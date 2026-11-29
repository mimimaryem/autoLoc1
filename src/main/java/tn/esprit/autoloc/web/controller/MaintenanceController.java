package tn.esprit.autoloc.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Maintenance;
import tn.esprit.autoloc.service.IMaintenanceService;

@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
@Tag(name = "Maintenance")
public class MaintenanceController {
    private final IMaintenanceService service;

    @GetMapping
    public List<Maintenance> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public Maintenance findById(@PathVariable("id") Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Maintenance create(@RequestBody Maintenance value) { return service.create(value); }

    @PutMapping("/{id}")
    public Maintenance update(@PathVariable("id") Long id, @RequestBody Maintenance value) {
        return service.update(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") Long id) { service.deleteById(id); }
}
