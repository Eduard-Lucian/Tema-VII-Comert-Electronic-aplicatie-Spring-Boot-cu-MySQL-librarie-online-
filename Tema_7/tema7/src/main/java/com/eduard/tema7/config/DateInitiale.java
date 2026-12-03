package com.eduard.tema7.config;

import com.eduard.tema7.model.Carte;
import com.eduard.tema7.repository.CarteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Adauga cateva carti in baza de date la pornirea aplicatiei,
 * ca sa nu pornim cu tabelul gol.
 *
 * @Component         -> Spring creeaza singur un obiect din aceasta clasa.
 * CommandLineRunner  -> metoda run() se executa automat dupa ce aplicatia a pornit.
 */
@Component
public class DateInitiale implements CommandLineRunner {

    private final CarteRepository carteRepository;

    // Dependency Injection: Spring ne "da" automat repository-ul prin constructor.
    public DateInitiale(CarteRepository carteRepository) {
        this.carteRepository = carteRepository;
    }

    @Override
    public void run(String... args) {
        // Adaugam datele doar daca tabelul este gol (altfel s-ar dubla la fiecare pornire).
        if (carteRepository.count() > 0) {
            System.out.println(">>> Tabelul carti are deja date, nu adaug nimic.");
            return;
        }

        List<Carte> carti = List.of(
                new Carte("Ion", "Liviu Rebreanu", "Roman", 1920, "DEMO-0001",
                        new BigDecimal("39.90"), 12,
                        "Romanul unui țăran ardelean pentru care pământul înseamnă totul.", null),
                new Carte("Enigma Otiliei", "George Călinescu", "Roman", 1938, "DEMO-0002",
                        new BigDecimal("44.50"), 8,
                        "Povestea lui Felix și a Otiliei, în Bucureștiul interbelic.", null),
                new Carte("Moromeții", "Marin Preda", "Roman", 1955, "DEMO-0003",
                        new BigDecimal("49.00"), 5,
                        "Viața familiei Moromete într-un sat din Câmpia Dunării.", null),
                new Carte("Maitreyi", "Mircea Eliade", "Roman", 1933, "DEMO-0004",
                        new BigDecimal("35.00"), 0,
                        "O poveste de dragoste petrecută în India.", null),
                new Carte("Poezii", "Mihai Eminescu", "Poezie", 1883, "DEMO-0005",
                        new BigDecimal("29.99"), 20,
                        "Volumul de poezii al poetului național.", null)
        );

        // saveAll -> cate un INSERT INTO carti (...) VALUES (...) pentru fiecare carte
        carteRepository.saveAll(carti);
        System.out.println(">>> Am adaugat " + carti.size() + " carti in baza de date.");
    }
}
