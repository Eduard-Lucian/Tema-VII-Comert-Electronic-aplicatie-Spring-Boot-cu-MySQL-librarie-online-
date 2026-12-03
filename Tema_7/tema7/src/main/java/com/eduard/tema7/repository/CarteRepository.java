package com.eduard.tema7.repository;

import com.eduard.tema7.model.Carte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository = stratul care comunica direct cu baza de date.
 *
 * Extinzand JpaRepository<Carte, Long> primim GATA FACUTE (fara sa scriem SQL):
 *   findAll()        -> SELECT * FROM carti
 *   findById(id)     -> SELECT * FROM carti WHERE id = ?
 *   save(carte)      -> INSERT (carte noua) sau UPDATE (carte existenta)
 *   deleteById(id)   -> DELETE FROM carti WHERE id = ?
 *   count()          -> SELECT COUNT(*) FROM carti
 *
 * <Carte, Long> = lucram cu entitatea Carte, iar cheia primara (id) este de tip Long.
 *
 * Metodele de mai jos sunt "query methods": Spring citeste NUMELE metodei
 * si genereaza singur interogarea SQL potrivita.
 */
public interface CarteRepository extends JpaRepository<Carte, Long> {

    // SELECT * FROM carti WHERE LOWER(autor) LIKE LOWER('%text%')
    List<Carte> findByAutorContainingIgnoreCase(String autor);

    // SELECT * FROM carti WHERE LOWER(titlu) LIKE LOWER('%text%')
    List<Carte> findByTitluContainingIgnoreCase(String titlu);

    // SELECT * FROM carti WHERE LOWER(gen) = LOWER('gen')
    List<Carte> findByGenIgnoreCase(String gen);

    // Verifica daca exista deja o carte cu acest ISBN (folosit la validare)
    boolean existsByIsbn(String isbn);
}
