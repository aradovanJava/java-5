package hr.radovan.springboot.repozitorij;

import hr.radovan.springboot.model.Korisnik;
import hr.radovan.springboot.repozitorij.jpa.StanUMorhu;

import java.util.List;

public interface StanUMorhuRepozitorij {
    List<StanUMorhu> dohvatiSveStanoveUMorhuZaKorisnika(Long korisnikId);
}
