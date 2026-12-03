package com.eduard.tema7.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Gestionarea centralizata a erorilor.
 *
 * @RestControllerAdvice -> "prinde" erorile aruncate in orice controller
 * si le transforma intr-un raspuns JSON clar, cu codul HTTP potrivit:
 *
 *   404 Not Found   -> cartea nu exista
 *   409 Conflict    -> ISBN duplicat
 *   400 Bad Request -> date invalide (ex: titlu gol, pret negativ, JSON gresit)
 */
@RestControllerAdvice
public class GestionareErori {

    @ExceptionHandler(CarteNegasitaException.class)
    public ResponseEntity<Map<String, Object>> carteNegasita(CarteNegasitaException ex) {
        return raspuns(HttpStatus.NOT_FOUND, ex.getMessage(), null);
    }

    @ExceptionHandler(IsbnDuplicatException.class)
    public ResponseEntity<Map<String, Object>> isbnDuplicat(IsbnDuplicatException ex) {
        return raspuns(HttpStatus.CONFLICT, ex.getMessage(), null);
    }

    // Aruncata de @Valid cand nu sunt respectate regulile din clasa Carte.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> dateInvalide(MethodArgumentNotValidException ex) {
        Map<String, String> campuri = new LinkedHashMap<>();
        for (FieldError eroare : ex.getBindingResult().getFieldErrors()) {
            campuri.put(eroare.getField(), eroare.getDefaultMessage());
        }
        return raspuns(HttpStatus.BAD_REQUEST, "Datele trimise nu sunt valide.", campuri);
    }

    // JSON scris gresit sau un camp cu tip gresit (ex: "pret": "abc").
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonGresit(HttpMessageNotReadableException ex) {
        return raspuns(HttpStatus.BAD_REQUEST, "Corpul cererii nu este un JSON valid pentru o carte.", null);
    }

    // Id-ul din adresa nu este numar (ex: /api/carti/abc).
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> parametruGresit(MethodArgumentTypeMismatchException ex) {
        return raspuns(HttpStatus.BAD_REQUEST, "Parametrul '" + ex.getName() + "' are o valoare gresita.", null);
    }

    // Construieste corpul raspunsului de eroare.
    private ResponseEntity<Map<String, Object>> raspuns(HttpStatus status, String mesaj, Object detalii) {
        Map<String, Object> corp = new LinkedHashMap<>();
        corp.put("data", LocalDateTime.now().withNano(0).toString());
        corp.put("status", status.value());
        corp.put("eroare", status.getReasonPhrase());
        corp.put("mesaj", mesaj);
        if (detalii != null) {
            corp.put("detalii", detalii);
        }
        return ResponseEntity.status(status).body(corp);
    }
}
