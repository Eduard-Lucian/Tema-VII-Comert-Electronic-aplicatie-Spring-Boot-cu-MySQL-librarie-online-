# Tema VII - Spring Boot

Tema VII la Comerț Electronic: instalarea și utilizarea Spring Boot, cu o aplicație de test.
Aplicația mea este o librărie online: pot vedea, căuta, adăuga, modifica și șterge cărți dintr-o bază de date MySQL.

Student: Corbeanu Eduard Lucian, grupa CR H A

## Ce am folosit

- Java 21
- Spring Boot 4.2.0 (Spring Web, Spring Data JPA, Validation)
- MySQL din WampServer
- Maven
- IntelliJ IDEA
- Postman

## Ce conține folderul

- `tema7/` - proiectul Spring Boot
- `tema7/capturi/` - capturi de ecran cu aplicația funcționând
- `Tema7 Spring Boot.pptx` - prezentarea temei
- `Tema7_Librarie_API.postman_collection.json` - colecția Postman cu cele 8 teste

## Cum se pornește

1. Se pornește WampServer și se creează în phpMyAdmin baza de date `tema7_db` (pe MySQL, portul 3306).
2. Se deschide folderul `tema7` în IntelliJ și se rulează `Tema7Application`.
   Tabelul `carti` se creează singur, iar la prima pornire se adaugă 5 cărți.
3. Interfața se deschide la `http://localhost:8081`.

## API

| Metodă | Adresă | Ce face |
| --- | --- | --- |
| GET | `/api/carti` | toate cărțile |
| GET | `/api/carti?autor=...` | căutare după titlu, autor sau gen |
| GET | `/api/carti/{id}` | o carte |
| POST | `/api/carti` | adaugă o carte |
| PUT | `/api/carti/{id}` | modifică o carte |
| DELETE | `/api/carti/{id}` | șterge o carte |

Testele se rulează în Postman: Import pentru fișierul colecției, apoi Run.
