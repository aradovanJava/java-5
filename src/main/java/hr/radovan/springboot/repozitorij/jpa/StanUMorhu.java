package hr.radovan.springboot.repozitorij.jpa;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "STAN_U_MORHU")
public class StanUMorhu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String adresa;
    private BigDecimal vrijednost;

    @ManyToOne
    @JoinColumn(name="korisnik_id", nullable=false)
    private KorisnikEntitet korisnikEntitet;

    public StanUMorhu() {
    }

    public StanUMorhu(Long id, String adresa, BigDecimal vrijednost, KorisnikEntitet korisnikEntitet) {
        this.id = id;
        this.adresa = adresa;
        this.vrijednost = vrijednost;
        this.korisnikEntitet = korisnikEntitet;
    }

    public StanUMorhu(Long id, String adresa, BigDecimal vrijednost) {
        this.id = id;
        this.adresa = adresa;
        this.vrijednost = vrijednost;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAdresa() {
        return adresa;
    }

    public void setAdresa(String adresa) {
        this.adresa = adresa;
    }

    public BigDecimal getVrijednost() {
        return vrijednost;
    }

    public void setVrijednost(BigDecimal vrijednost) {
        this.vrijednost = vrijednost;
    }

    public KorisnikEntitet getkorisnikEntitet() {
        return korisnikEntitet;
    }

    public void setkorisnikEntitet(KorisnikEntitet korisnikEntitet) {
        this.korisnikEntitet = korisnikEntitet;
    }
}
