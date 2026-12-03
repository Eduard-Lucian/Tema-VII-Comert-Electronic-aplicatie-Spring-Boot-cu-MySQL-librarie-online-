package com.eduard.tema7.exception;

/**
 * Eroare aruncata cand cautam o carte dupa id si ea nu exista in baza de date.
 * Mai tarziu o vom transforma intr-un raspuns HTTP 404 (Not Found).
 */
public class CarteNegasitaException extends RuntimeException {

    public CarteNegasitaException(Long id) {
        super("Cartea cu id-ul " + id + " nu a fost gasita.");
    }
}
