package com.eduard.tema7.controller;

import com.eduard.tema7.model.Carte;
import com.eduard.tema7.service.CarteService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * Controller REST = "usa de intrare" in aplicatie.
 * Primeste cererile HTTP (din browser, Postman sau pagina web), le trimite la Service
 * si intoarce raspunsul in format JSON.
 *
 * @RestController   -> clasa raspunde la cereri HTTP, iar ce returneaza devine JSON.
 * @RequestMapping   -> toate adresele din clasa incep cu /api/carti
 *
 *   GET    /api/carti          -> toate cartile (optional: ?titlu=  ?autor=  ?gen=)
 *   GET    /api/carti/{id}     -> o carte
 *   POST   /api/carti          -> adauga o carte
 *   PUT    /api/carti/{id}     -> modifica o carte
 *   DELETE /api/carti/{id}     -> sterge o carte
 */
@RestController
@RequestMapping("/api/carti")
public class CarteRestController {

    private final CarteService carteService;

    public CarteRestController(CarteService carteService) {
        this.carteService = carteService;
    }

    // GET /api/carti  sau  GET /api/carti?autor=eminescu
    @GetMapping
    public List<Carte> listaCarti(@RequestParam(required = false) String titlu,
                                  @RequestParam(required = false) String autor,
                                  @RequestParam(required = false) String gen) {
        return carteService.cauta(titlu, autor, gen);
    }

    // GET /api/carti/1
    @GetMapping("/{id}")
    public Carte oCarte(@PathVariable Long id) {
        return carteService.gasesteDupaId(id);
    }

    // POST /api/carti  (cartea se trimite in corpul cererii, ca JSON)
    // @Valid -> verifica regulile din clasa Carte (@NotBlank, @Min etc.) inainte de salvare
    // Raspuns: 201 Created + adresa noii carti in header-ul "Location"
    @PostMapping
    public ResponseEntity<Carte> adaugaCarte(@Valid @RequestBody Carte carte) {
        Carte salvata = carteService.adauga(carte);
        URI adresa = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvata.getId())
                .toUri();
        return ResponseEntity.created(adresa).body(salvata);
    }

    // PUT /api/carti/1  (datele noi se trimit ca JSON)
    @PutMapping("/{id}")
    public Carte modificaCarte(@PathVariable Long id, @Valid @RequestBody Carte carte) {
        return carteService.actualizeaza(id, carte);
    }

    // DELETE /api/carti/1
    // Raspuns: 204 No Content (s-a sters, nu mai avem ce trimite inapoi)
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> stergeCarte(@PathVariable Long id) {
        carteService.sterge(id);
        return ResponseEntity.noContent().build();
    }
}
