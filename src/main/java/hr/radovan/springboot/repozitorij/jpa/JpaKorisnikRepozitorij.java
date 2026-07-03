package hr.radovan.springboot.repozitorij.jpa;

import hr.radovan.springboot.model.Korisnik;
import hr.radovan.springboot.repozitorij.KorisnikRepozitorij;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ADAPTER 3 — Spring Data JPA (Hibernate).
 *
 * Aktivira se kada je:  app.repozitorij = jpa   (zadana vrijednost)
 *
 * Najviša razina apstrakcije: ORM, persistence context, lijeno učitavanje,
 * dirty-checking. Najmanje koda za standardni CRUD, ali i najviše "magije".
 */
@Repository
@ConditionalOnProperty(name = "app.repozitorij", havingValue = "jpa", matchIfMissing = true)
public class JpaKorisnikRepozitorij implements KorisnikRepozitorij {

    private final KorisnikJpaCrudRepo repo;

    public JpaKorisnikRepozitorij(KorisnikJpaCrudRepo repo) {
        this.repo = repo;
    }

    @Override
    public List<Korisnik> dohvatiSve() {
        return repo.findAll().stream().map(JpaKorisnikRepozitorij::uDomenu).toList();
    }

    @Override
    public Optional<Korisnik> dohvatiPoId(Long id) {
        return repo.findById(id).map(JpaKorisnikRepozitorij::uDomenu);
    }

    @Override
    public Korisnik spremi(Korisnik k) {
        return uDomenu(repo.save(uEntitet(k)));
    }

    @Override
    public void obrisi(Long id) {
        repo.deleteById(id);
    }

    @Override
    public List<Korisnik> dohvatiPoGradu(String grad) {
        return repo.findByGradIgnoreCase(grad).stream().map(JpaKorisnikRepozitorij::uDomenu).toList();
    }

    // ----- mapiranje -----

    private static Korisnik uDomenu(KorisnikEntitet e) {
        return new Korisnik(e.getId(), e.getIme(), e.getEmail(), e.getGrad());
    }

    private static KorisnikEntitet uEntitet(Korisnik k) {
        return new KorisnikEntitet(k.getId(), k.getIme(), k.getEmail(), k.getGrad());
    }
}
