package com.eduard.tema7.exception;

/**
 * Eroare aruncata cand incercam sa salvam o carte cu un ISBN care exista deja.
 * Mai tarziu o vom transforma intr-un raspuns HTTP 409 (Conflict).
 */
public class IsbnDuplicatException extends RuntimeException {

    public IsbnDuplicatException(String isbn) {
        super("Exista deja o carte cu ISBN-ul " + isbn + ".");
    }
}
