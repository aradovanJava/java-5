package hr.radovan.springboot.repozitorij;

import hr.radovan.springboot.model.Korisnik;

import java.util.List;
import java.util.Optional;

/**
 * PORT — tehnološki neutralno sučelje repozitorija.
 *
 * Poslovni sloj (KorisnikServisImpl) ovisi SAMO o ovom sučelju, nikad o
 * konkretnoj tehnologiji. Tri adaptera (JdbcTemplate, Spring Data JDBC,
 * Spring Data JPA) implementiraju ovo sučelje, a koji će se aktivirati
 * određuje jedna postavka u application.properties:
 *
 *     app.repozitorij = jdbc-template | data-jdbc | jpa
 */
public interface KorisnikRepozitorij {

    List<Korisnik> dohvatiSve();

    Optional<Korisnik> dohvatiPoId(Long id);

    /** Sprema korisnika: INSERT ako je id == null, inače UPDATE. Vraća spremljeni zapis (s id-em). */
    Korisnik spremi(Korisnik korisnik);

    void obrisi(Long id);

    /** Vlastiti upit — filtriranje po gradu (neosjetljivo na velika/mala slova). */
    List<Korisnik> dohvatiPoGradu(String grad);
}
