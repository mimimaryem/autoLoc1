package tn.esprit.autoloc.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.service.IEmployeService;

@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
@Tag(name = "Employe")
public class EmployeController {
    private final IEmployeService service;

    @GetMapping
    public List<Employe> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public Employe findById(@PathVariable("id") Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employe create(@RequestBody Employe value) { return service.create(value); }

    @PutMapping("/{id}")
    public Employe update(@PathVariable("id") Long id, @RequestBody Employe value) {
        return service.update(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") Long id) { service.deleteById(id); }
}
