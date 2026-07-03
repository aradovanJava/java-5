package hr.radovan.springboot.repozitorij.datajdbc;

import hr.radovan.springboot.model.Korisnik;
import hr.radovan.springboot.repozitorij.KorisnikRepozitorij;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * ADAPTER 2 — Spring Data JDBC.
 *
 * Aktivira se kada je:  app.repozitorij = data-jdbc
 *
 * Koristi automatski generirani CrudRepository i mapira tehnološki "redak"
 * (KorisnikRedak) u domenski model (Korisnik). "Sredina" između JdbcTemplatea
 * i JPA: dobivamo gotove CRUD metode, ali bez Hibernate sloja.
 */
@Repository
@ConditionalOnProperty(name = "app.repozitorij", havingValue = "data-jdbc")
public class DataJdbcKorisnikRepozitorij implements KorisnikRepozitorij {

    private final KorisnikJdbcCrudRepo repo;

    public DataJdbcKorisnikRepozitorij(KorisnikJdbcCrudRepo repo) {
        this.repo = repo;
    }

    @Override
    public List<Korisnik> dohvatiSve() {
        List<Korisnik> rezultat = new ArrayList<>();
        repo.findAll().forEach(r -> rezultat.add(uDomenu(r)));
        return rezultat;
    }

    @Override
    public Optional<Korisnik> dohvatiPoId(Long id) {
        return repo.findById(id).map(DataJdbcKorisnikRepozitorij::uDomenu);
    }

    @Override
    public Korisnik spremi(Korisnik k) {
        // save() radi i INSERT (id == null) i UPDATE (id != null)
        KorisnikRedak spremljen = repo.save(uRedak(k));
        return uDomenu(spremljen);
    }

    @Override
    public void obrisi(Long id) {
        repo.deleteById(id);
    }

    @Override
    public List<Korisnik> dohvatiPoGradu(String grad) {
        List<Korisnik> rezultat = new ArrayList<>();
        repo.pronadiPoGradu(grad).forEach(r -> rezultat.add(uDomenu(r)));
        return rezultat;
    }

    // ----- mapiranje -----

    private static Korisnik uDomenu(KorisnikRedak r) {
        return new Korisnik(r.getId(), r.getIme(), r.getEmail(), r.getGrad());
    }

    private static KorisnikRedak uRedak(Korisnik k) {
        return new KorisnikRedak(k.getId(), k.getIme(), k.getEmail(), k.getGrad());
    }
}
