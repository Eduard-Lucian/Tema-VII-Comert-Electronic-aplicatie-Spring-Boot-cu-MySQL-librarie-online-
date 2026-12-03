package com.eduard.tema7.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Entitatea Carte = o carte din libraria online.
 *
 * @Entity  -> clasa este "legata" de un tabel din baza de date.
 * @Table   -> numele tabelului din MySQL va fi "carti".
 * Fiecare camp (atribut) din clasa devine o coloana in tabel.
 * Hibernate creeaza singur tabelul la pornire (spring.jpa.hibernate.ddl-auto=update).
 */
@Entity
@Table(name = "carti")
public class Carte {

    // Cheia primara (PRIMARY KEY). IDENTITY = MySQL o genereaza singur (AUTO_INCREMENT).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Titlul este obligatoriu si are maxim 200 de caractere.
    @NotBlank(message = "Titlul este obligatoriu")
    @Size(max = 200, message = "Titlul poate avea maxim 200 de caractere")
    @Column(nullable = false, length = 200)
    private String titlu;

    // Autorul este obligatoriu.
    @NotBlank(message = "Autorul este obligatoriu")
    @Size(max = 150, message = "Autorul poate avea maxim 150 de caractere")
    @Column(nullable = false, length = 150)
    private String autor;

    // Genul cartii (ex: Roman, Poezie, Istorie). Optional.
    @Size(max = 50, message = "Genul poate avea maxim 50 de caractere")
    @Column(length = 50)
    private String gen;

    // Anul aparitiei. Optional, dar daca e completat trebuie sa fie realist.
    @Min(value = 1450, message = "Anul aparitiei trebuie sa fie cel putin 1450")
    @Max(value = 2100, message = "Anul aparitiei nu poate depasi 2100")
    private Integer anAparitie;

    // Codul ISBN (identificatorul international al unei carti). Optional, dar unic.
    @Size(max = 20, message = "ISBN-ul poate avea maxim 20 de caractere")
    @Column(unique = true, length = 20)
    private String isbn;

    // Pretul in lei. BigDecimal se foloseste pentru bani (fara erori de rotunjire).
    @NotNull(message = "Pretul este obligatoriu")
    @DecimalMin(value = "0.0", message = "Pretul nu poate fi negativ")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pret;

    // Cate bucati sunt in stoc.
    @NotNull(message = "Stocul este obligatoriu")
    @Min(value = 0, message = "Stocul nu poate fi negativ")
    @Column(nullable = false)
    private Integer stoc;

    // Descriere scurta a cartii. Optional.
    @Size(max = 1000, message = "Descrierea poate avea maxim 1000 de caractere")
    @Column(length = 1000)
    private String descriere;

    // Link catre imaginea copertii. Optional.
    @Size(max = 500, message = "Link-ul imaginii poate avea maxim 500 de caractere")
    @Column(length = 500)
    private String imagineUrl;

    // Constructor gol - obligatoriu pentru JPA/Hibernate.
    public Carte() {
    }

    // Constructor cu toate campurile (fara id, pe care il genereaza baza de date).
    public Carte(String titlu, String autor, String gen, Integer anAparitie, String isbn,
                 BigDecimal pret, Integer stoc, String descriere, String imagineUrl) {
        this.titlu = titlu;
        this.autor = autor;
        this.gen = gen;
        this.anAparitie = anAparitie;
        this.isbn = isbn;
        this.pret = pret;
        this.stoc = stoc;
        this.descriere = descriere;
        this.imagineUrl = imagineUrl;
    }

    // ===== Getteri si setteri: metode prin care citim / modificam campurile =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitlu() {
        return titlu;
    }

    public void setTitlu(String titlu) {
        this.titlu = titlu;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public String getGen() {
        return gen;
    }

    public void setGen(String gen) {
        this.gen = gen;
    }

    public Integer getAnAparitie() {
        return anAparitie;
    }

    public void setAnAparitie(Integer anAparitie) {
        this.anAparitie = anAparitie;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public BigDecimal getPret() {
        return pret;
    }

    public void setPret(BigDecimal pret) {
        this.pret = pret;
    }

    public Integer getStoc() {
        return stoc;
    }

    public void setStoc(Integer stoc) {
        this.stoc = stoc;
    }

    public String getDescriere() {
        return descriere;
    }

    public void setDescriere(String descriere) {
        this.descriere = descriere;
    }

    public String getImagineUrl() {
        return imagineUrl;
    }

    public void setImagineUrl(String imagineUrl) {
        this.imagineUrl = imagineUrl;
    }
}
