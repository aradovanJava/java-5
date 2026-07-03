# Spring Boot primjer

Spring Boot refaktor prethodne Spring MVC aplikacije — ista funkcionalnost, gotovo bez konfiguracije:

- **Spring MVC + Thymeleaf** — CRUD ekrani (GET/POST/PUT/DELETE)
- **REST API** (`@RestController`) — JSON CRUD pod `/api/korisnici`
- **H2 in-memory baza** + **Spring Data JPA** (Hibernate)
- **Spring Security** — *form login* za web i **JWT (access + refresh)** za REST
- **Ugrađeni (embedded) Tomcat** + **runnable JAR**

Gradi se na **Spring Boot 4.1.0** (Spring Framework 7, Spring Security 7) i **Javi 25**.

---

## 1. Što se promijenilo u odnosu na Spring MVC verziju

| Spring MVC (bez Boota) | Spring Boot |
|---|---|
| `WebInitializer` (DispatcherServlet) | **obrisano** — autokonfiguracija |
| `RootConfig` (DataSource, EMF, TxManager) | **obrisano** — `application.properties` |
| `WebConfig` (Thymeleaf beanovi) | **obrisano** — `starter-thymeleaf` |
| `SecurityInitializer` | **obrisano** — Boot registrira filter |
| pojedinačne ovisnosti + verzije | **starteri** + `spring-boot-starter-parent` |
| WAR na vanjski Tomcat | **runnable JAR** + ugrađeni Tomcat |
| pokretanje: deploy u Tomcat | `mvn spring-boot:run` ili `java -jar` |

**Ostalo je nepromijenjeno:** controlleri, servisi, repozitoriji, entitet, JWT klase,
Thymeleaf predlošci i `SecurityFilterChain` beanovi. Dodana je samo glavna klasa
`Aplikacija` s `@SpringBootApplication`.

> Thymeleaf predlošci sada su u `src/main/resources/templates/`, a CSS u
> `src/main/resources/static/css/` (Boot konvencije, umjesto `WEB-INF/views`).

---

## 2. Priprema okruženja za Javu 25

### 2.1. JDK 25
Instaliraj **JDK 25** (npr. [Eclipse Temurin 25](https://adoptium.net/)).

**Windows**
```
JAVA_HOME = C:\Java\jdk-25
Path     += %JAVA_HOME%\bin
```
**Linux / macOS (SDKMAN)**
```bash
sdk install java 25-tem
sdk use java 25-tem
```
Provjera:
```bash
java -version    # mora pisati 25
```

### 2.2. Maven
IntelliJ ima ugrađeni Maven. Ako koristiš vlastiti, provjeri da koristi JDK 25:
```bash
mvn -v
```

> **Spring Boot 4.1** ima prvorazrednu podršku za Javu 25 (kompatibilno do Jave 26),
> pa ti **ne treba** vanjski Tomcat — server je ugrađen.

---

## 3. Pokretanje u IntelliJ IDEA

1. `File` → `Open…` → odaberi mapu `spring-boot-primjer` (s `pom.xml`).
2. IntelliJ povuče ovisnosti (Spring Boot 4.1, Hibernate, Thymeleaf, jjwt…).
3. `File` → `Project Structure` → `Project` → **SDK = 25**, **Language level = 25**.
4. Otvori `Aplikacija.java` i klikni ▶ pokraj `main` metode (ili desni klik → *Run 'Aplikacija'*).
5. U konzoli se pojavi `Tomcat started on port 8080` → otvori `http://localhost:8080/`.

> Community i Ultimate izdanje rade jednako — nije potrebna nikakva Tomcat
> konfiguracija jer je server ugrađen u aplikaciju.

Alternativa iz terminala:
```bash
mvn spring-boot:run
```

---

## 4. Runnable JAR (bez IDE-a)

```bash
mvn clean package
java -jar target/spring-boot-primjer.jar
```
`mvn package` (preko `spring-boot-maven-plugin`) izgradi **runnable (fat) JAR** koji
sadrži aplikaciju, sve ovisnosti i ugrađeni Tomcat. Pokreće se bilo gdje gdje postoji JDK 25.

---

## 5. Korištenje aplikacije

### 5.1. Web (Thymeleaf) — prijava obavezna

| URL | Opis |
|---|---|
| `/` → `/korisnici` | popis korisnika (GET) |
| `/korisnici/novi` | obrazac za unos (POST) |
| `/korisnici/{id}/uredi` | uređivanje (PUT preko `_method`) |
| gumb „Obriši" | brisanje (DELETE preko `_method`) |
| `/login` | login ekran |

**Demo korisnici:** `ana / tajna` (ADMIN, USER) · `ivo / 123` (USER).

### 5.2. REST API + JWT

**Prijava (dobivanje tokena):**
```bash
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"ana","password":"tajna"}'
# -> { "accessToken":"...", "refreshToken":"...", "tipTokena":"Bearer" }
```
**Zaštićeni poziv:**
```bash
curl http://localhost:8080/api/korisnici -H "Authorization: Bearer <ACCESS>"
```
**Stvaranje:**
```bash
curl -X POST http://localhost:8080/api/korisnici \
  -H "Authorization: Bearer <ACCESS>" -H "Content-Type: application/json" \
  -d '{"ime":"Dario Darić","email":"dario@example.com","grad":"Osijek"}'
```
**Obnova access tokena:**
```bash
curl -X POST http://localhost:8080/api/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<REFRESH>"}'
```

> Trajanje tokena i tajni ključ mijenjaš u `application.properties`
> (`app.jwt.access-min`, `app.jwt.refresh-days`, `app.jwt.secret`).

---

## 6. Struktura

```
spring-boot-primjer/
├── pom.xml                         spring-boot-starter-parent 4.1.0, Java 25, starteri
└── src/
    ├── main/
    │   ├── java/hr/radovan/springboot/
    │   │   ├── Aplikacija.java                @SpringBootApplication + main
    │   │   ├── model/Korisnik.java            @Entity
    │   │   ├── repo/KorisnikRepo.java         JpaRepository
    │   │   ├── servis/                        @Service, @Transactional
    │   │   ├── web/                           @Controller (Thymeleaf) + LoginController
    │   │   ├── rest/                          @RestController + AuthRestController (JWT)
    │   │   ├── security/                      SecurityConfig, JwtService, JwtAuthenticationFilter
    │   │   └── dto/                           records (login/refresh/token)
    │   └── resources/
    │       ├── application.properties         SVA konfiguracija (umjesto Java/XML)
    │       ├── data.sql                        demo podaci
    │       ├── templates/                      Thymeleaf: korisnici, dodaj, uredi, login
    │       └── static/css/stil.css
    └── test/java/.../AplikacijaTests.java      @SpringBootTest (kontekst se podigne)
```

## 7. Ideje za vježbu

1. Uključi **H2 konzolu** (`spring.h2.console.enabled=true`) i dopusti `/h2-console/**` u Securityju.
2. Dodaj **Actuator** (`spring-boot-starter-actuator`) i pogledaj `/actuator/health`.
3. **Profili**: `application-dev.properties` / `application-prod.properties`.
4. Spremi korisnike u bazu (`UserDetailsService` nad JPA repozitorijem).
5. Globalna obrada iznimaka `@RestControllerAdvice`.
6. Napiši testove: `@WebMvcTest` (controlleri) i `@DataJpaTest` (repozitorij).

---
doc. dr. sc. Aleksander Radovan, prof. struč. stud.
