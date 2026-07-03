# REFAKTOR — jedna postavka, tri tehnologije pristupa podatcima

Aplikacija je refaktorirana tako da se cijeli sloj pristupa podatcima prebacuje
**jednom postavkom** u `src/main/resources/application.properties`:

```properties
# jdbc-template | data-jdbc | jpa
app.repozitorij=jpa
```

Promijenite vrijednost, ponovno pokrenite — ostatak aplikacije (web, REST,
servis, sigurnost) ostaje **potpuno nepromijenjen**.

---

## Ideja: Port & Adapter (heksagonalni pristup)

```
   web / REST kontroleri
            │
            ▼
     KORISNIKServis  ──►  KORISNIKRepozitorij   (PORT — sučelje)
                                  ▲
            ┌─────────────────────┼─────────────────────┐
            │                     │                     │
   JdbcTemplate…            DataJdbc…              Jpa…           (ADAPTERI)
  (app.repozitorij=         (app.repozitorij=     (app.repozitorij=
    jdbc-template)            data-jdbc)            jpa)
```

- **Domena** `model/KORISNIK` je čisti POJO — bez ijedne persistence anotacije.
- **Port** `repozitorij/KORISNIKRepozitorij` je tehnološki neutralno sučelje.
- **Tri adaptera**, svaki označen s `@ConditionalOnProperty`, implementiraju port.
- **Servis** ovisi samo o portu; Spring ubrizga onaj adapter koji je aktivan.

Samo **jedan** bean tipa `KORISNIKRepozitorij` postoji u kontekstu u danom
trenutku — onaj čiji `@ConditionalOnProperty` odgovara postavci.

---

## Što je promijenjeno u odnosu na polazni projekt

| Datoteka | Promjena |
|---|---|
| `model/KORISNIK.java` | uklonjene JPA anotacije → čisti POJO |
| `repo/KORISNIKRepo.java` | **obrisano** (zamijenjeno portom + adapterima) |
| `repozitorij/KORISNIKRepozitorij.java` | **novo** — port (sučelje) |
| `repozitorij/jdbctemplate/…` | **novo** — adapter na JdbcTemplate |
| `repozitorij/datajdbc/…` | **novo** — `KORISNIKRedak`, `CrudRepository`, adapter |
| `repozitorij/jpa/…` | **novo** — `KORISNIKEntitet`, `JpaRepository`, adapter |
| `servis/KORISNIKServisImpl.java` | ovisi o portu; `spremi` radi INSERT/UPDATE |
| `rest/KORISNIKRestController.java` | dodan `GET /api/korisnici/grad/{grad}` |
| `pom.xml` | dodani `starter-data-jdbc` i `starter-jdbc` |
| `resources/schema.sql` | **novo** — shema se stvara eksplicitno |
| `resources/application.properties` | `app.repozitorij`, `ddl-auto=none`, `sql.init.mode=always` |

---

## Zašto tri Spring Data modula koegzistiraju bez sukoba

Na classpathu su istovremeno `spring-data-jpa` i `spring-data-jdbc`. Spring Data
koristi **strogu (strict) detekciju**: repozitorij pripada modulu prema
anotacijama svoje domenske klase i baznom sučelju.

- `KORISNIKJpaCrudRepo extends JpaRepository<KORISNIKEntitet, …>` →
  `KORISNIKEntitet` ima `@jakarta.persistence.Entity` → **JPA modul**.
- `KORISNIKJdbcCrudRepo extends CrudRepository<KORISNIKRedak, …>` →
  `KORISNIKRedak` ima `@org.springframework.data.relational…Table` → **JDBC modul**.

Zato ih Spring ispravno razdvaja. (Ako biste ikad htjeli i fizički isključiti
neaktivni modul, dodajte `@EnableJpaRepositories` / `@EnableJdbcRepositories` s
`basePackages` unutar konfiguracije zaštićene istim `@ConditionalOnProperty`.)

---

## Pokretanje i provjera

```bash
# JPA (zadano)
mvn spring-boot:run

# Spring Data JDBC
mvn spring-boot:run -Dspring-boot.run.arguments=--app.repozitorij=data-jdbc

# JdbcTemplate
mvn spring-boot:run -Dspring-boot.run.arguments=--app.repozitorij=jdbc-template
```

Web CRUD: `http://localhost:8080/korisnici` (prijava: `ana / tajna`).
REST: `GET http://localhost:8080/api/korisnici` (uz JWT — vidi `README.md`),
filtar: `GET http://localhost:8080/api/korisnici/grad/Zagreb`.

Ponašanje aplikacije je **identično** u sve tri varijante — mijenja se samo
tehnologija u pozadini (vidljivo u SQL logu).

> Cilj: Java 25 + Spring Boot 4.1 (Spring Framework 7, Spring Data 2026.0.0).
> Projekt otvorite u IntelliJ IDEA i pokrenite `Aplikacija.main`.
