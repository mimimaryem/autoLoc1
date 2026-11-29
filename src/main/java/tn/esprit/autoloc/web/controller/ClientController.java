package tn.esprit.autoloc.web.controller;

import java.util.List;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.domain.Client;
import tn.esprit.autoloc.service.IClientService;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Client")
public class ClientController {
    private final IClientService service;

    @GetMapping
    public List<Client> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public Client findById(@PathVariable("id") Long id) { return service.findById(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Client create(@RequestBody Client value) { return service.create(value); }

    @PutMapping("/{id}")
    public Client update(@PathVariable("id") Long id, @RequestBody Client value) {
        return service.update(id, value);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") Long id) { service.deleteById(id); }

    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.CREATED)
    public List<Client> createAll(@RequestBody List<Client> values) {
        return service.createAll(values);
    }
}
