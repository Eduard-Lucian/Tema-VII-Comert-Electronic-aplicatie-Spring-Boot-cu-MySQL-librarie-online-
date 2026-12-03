package com.eduard.tema7.service;

import com.eduard.tema7.exception.CarteNegasitaException;
import com.eduard.tema7.exception.IsbnDuplicatException;
import com.eduard.tema7.model.Carte;
import com.eduard.tema7.repository.CarteRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service = stratul cu LOGICA aplicatiei (regulile "de business").
 *
 * Controller-ul (pasul urmator) primeste cererile de la utilizator si le trimite aici.
 * Service-ul decide CE se intampla (verificari, reguli) si foloseste Repository-ul
 * pentru a citi / scrie in baza de date.
 *
 *   Controller  ->  Service  ->  Repository  ->  MySQL
 *
 * @Service      -> Spring creeaza singur un obiect din aceasta clasa (un "bean").
 * @Transactional -> operatiile din metoda se fac intr-o tranzactie:
 *                   ori reusesc toate, ori nu se salveaza nimic.
 */
@Service
public class CarteService {

    private final CarteRepository carteRepository;

    // Dependency Injection prin constructor: Spring ne da repository-ul.
    public CarteService(CarteRepository carteRepository) {
        this.carteRepository = carteRepository;
    }

    // ===== CITIRE =====

    // Toate cartile, ordonate dupa id.
    @Transactional(readOnly = true)
    public List<Carte> toateCartile() {
        return carteRepository.findAll(Sort.by("id"));
    }

    // O singura carte. Daca nu exista -> CarteNegasitaException (va deveni 404).
    @Transactional(readOnly = true)
    public Carte gasesteDupaId(Long id) {
        return carteRepository.findById(id)
                .orElseThrow(() -> new CarteNegasitaException(id));
    }

    // Cautare dupa titlu, autor sau gen (se foloseste primul criteriu completat).
    @Transactional(readOnly = true)
    public List<Carte> cauta(String titlu, String autor, String gen) {
        if (esteCompletat(titlu)) {
            return carteRepository.findByTitluContainingIgnoreCase(titlu.trim());
        }
        if (esteCompletat(autor)) {
            return carteRepository.findByAutorContainingIgnoreCase(autor.trim());
        }
        if (esteCompletat(gen)) {
            return carteRepository.findByGenIgnoreCase(gen.trim());
        }
        return toateCartile();
    }

    // ===== ADAUGARE =====

    @Transactional
    public Carte adauga(Carte carte) {
        carte.setId(null); // id-ul il genereaza baza de date, nu il primim de la utilizator
        carte.setIsbn(curataIsbn(carte.getIsbn()));

        // Regula: nu pot exista doua carti cu acelasi ISBN.
        if (carte.getIsbn() != null && carteRepository.existsByIsbn(carte.getIsbn())) {
            throw new IsbnDuplicatException(carte.getIsbn());
        }
        return carteRepository.save(carte); // INSERT INTO carti ...
    }

    // ===== MODIFICARE =====

    @Transactional
    public Carte actualizeaza(Long id, Carte dateNoi) {
        Carte existenta = gasesteDupaId(id); // 404 daca nu exista

        String isbnNou = curataIsbn(dateNoi.getIsbn());
        boolean isbnSchimbat = isbnNou != null && !isbnNou.equals(existenta.getIsbn());
        if (isbnSchimbat && carteRepository.existsByIsbn(isbnNou)) {
            throw new IsbnDuplicatException(isbnNou);
        }

        existenta.setTitlu(dateNoi.getTitlu());
        existenta.setAutor(dateNoi.getAutor());
        existenta.setGen(dateNoi.getGen());
        existenta.setAnAparitie(dateNoi.getAnAparitie());
        existenta.setIsbn(isbnNou);
        existenta.setPret(dateNoi.getPret());
        existenta.setStoc(dateNoi.getStoc());
        existenta.setDescriere(dateNoi.getDescriere());
        existenta.setImagineUrl(dateNoi.getImagineUrl());

        return carteRepository.save(existenta); // UPDATE carti SET ... WHERE id = ?
    }

    // ===== STERGERE =====

    @Transactional
    public void sterge(Long id) {
        Carte carte = gasesteDupaId(id); // 404 daca nu exista
        carteRepository.delete(carte);   // DELETE FROM carti WHERE id = ?
    }

    // ===== Metode ajutatoare =====

    private boolean esteCompletat(String text) {
        return text != null && !text.isBlank();
    }

    // Un ISBN gol ("" sau doar spatii) il salvam ca NULL, ca sa nu se "bata" cu indexul unic.
    private String curataIsbn(String isbn) {
        return esteCompletat(isbn) ? isbn.trim() : null;
    }
}
