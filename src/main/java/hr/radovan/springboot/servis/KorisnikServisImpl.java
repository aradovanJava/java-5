package hr.radovan.springboot.servis;

import hr.radovan.springboot.model.Korisnik;
import hr.radovan.springboot.repozitorij.KorisnikRepozitorij;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Poslovni sloj — NE ovisi o konkretnoj tehnologiji repozitorija, nego o portu
 * (KorisnikRepozitorij). Spring ubrizgava onu implementaciju koja je aktivna
 * prema postavci app.repozitorij. Ovaj razred je IDENTIČAN bez obzira na to
 * koristi li se JdbcTemplate, Spring Data JDBC ili Spring Data JPA.
 *
 * @Transactional radi jednako u sve tri tehnologije (Spring upravlja transakcijom
 * nad istim DataSourceom).
 */
@Service
@Transactional
@Slf4j
public class KorisnikServisImpl implements KorisnikServis {

    private final KorisnikRepozitorij repo;

    public KorisnikServisImpl(KorisnikRepozitorij repo) {
        this.repo = repo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Korisnik> dohvatiSve() {
        log.debug("Započet dohvat svih podataka iz baze o korisnicma...");
        long startTime = Instant.now().toEpochMilli();
        List<Korisnik> korisnici = repo.dohvatiSve();
        long endTime = Instant.now().toEpochMilli();
        log.debug("Završen dohvat svih podataka iz baze o korisnicima, trajalo je " + (endTime - startTime) + " ms");
        return korisnici;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Korisnik> dohvati(Long id) {
        return repo.dohvatiPoId(id);
    }

    @Override
    public Korisnik spremi(Korisnik korisnik) {
        korisnik.setId(null); // novi zapis -> INSERT
        return repo.spremi(korisnik);
    }

    @Override
    public Korisnik azuriraj(Long id, Korisnik izmjene) {
        Korisnik k = repo.dohvatiPoId(id)
                .orElseThrow(() -> new NoSuchElementException("Korisnik nije pronađen: " + id));
        k.setIme(izmjene.getIme());
        k.setEmail(izmjene.getEmail());
        k.setGrad(izmjene.getGrad());
        //log.debug("Započeto ažuriranje svih podataka u bazi o korisnicma...");
        //long startTime = Instant.now().toEpochMilli();
        Korisnik azuriraniKORISNIK = repo.spremi(k); // id != null -> UPDATE
        //long endTime = Instant.now().toEpochMilli();
        //log.debug("Završeno ažuriranje svih podataka iz baze o korisnicima, trajalo je " + (endTime - startTime) + " ms");
        return azuriraniKORISNIK;
    }

    @Override
    public void azurirajSve() {
        List<Korisnik> korisniciZaAzuriranjeList = dohvatiSve();
        korisniciZaAzuriranjeList.stream().forEach(k -> k.setIme(k.getIme() + "1"));
        log.debug("Započeto ažuriranje svih podataka u bazi o korisnicma...");
        long startTime = Instant.now().toEpochMilli();
        korisniciZaAzuriranjeList.stream().forEach(k -> azuriraj(k.getId(), k));
        long endTime = Instant.now().toEpochMilli();
        log.debug("Završeno ažuriranje svih podataka iz baze o korisnicima, trajalo je " + (endTime - startTime) + " ms");
    }

    @Override
    public void obrisi(Long id) {
        repo.obrisi(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Korisnik> dohvatiPoGradu(String grad) {
        return repo.dohvatiPoGradu(grad);
    }
}
