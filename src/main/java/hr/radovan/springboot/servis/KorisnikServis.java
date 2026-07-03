package hr.radovan.springboot.servis;

import hr.radovan.springboot.model.Korisnik;

import java.util.List;
import java.util.Optional;

public interface KorisnikServis {

    List<Korisnik> dohvatiSve();

    Optional<Korisnik> dohvati(Long id);

    Korisnik spremi(Korisnik korisnik);

    Korisnik azuriraj(Long id, Korisnik izmjene);

    void azurirajSve();

    void obrisi(Long id);

    List<Korisnik> dohvatiPoGradu(String grad);
}
