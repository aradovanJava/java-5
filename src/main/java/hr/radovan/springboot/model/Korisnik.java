package hr.radovan.springboot.model;

/**
 * Domenski model korisnika — ČISTI POJO bez ijedne persistence anotacije.
 *
 * Ovo je ključ refaktora: domena ne zna NIŠTA o tome kako se podatci pohranjuju.
 * Svaki repozitorij (JdbcTemplate / Spring Data JDBC / Spring Data JPA) mapira
 * između svoje tehnološke klase i ovog domenskog modela.
 *
 * Servis, web i REST kontroleri rade isključivo s ovim tipom — pa se mogu
 * mijenjati repozitoriji bez ikakve promjene u poslovnom sloju.
 */
public class Korisnik {

    private Long id;
    private String ime;
    private String email;
    private String grad;

    public Korisnik() {
    }

    public Korisnik(Long id, String ime, String email, String grad) {
        this.id = id;
        this.ime = ime;
        this.email = email;
        this.grad = grad;
    }

    public Korisnik(String ime, String email, String grad) {
        this(null, ime, email, grad);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getIme() { return ime; }
    public void setIme(String ime) { this.ime = ime; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getGrad() { return grad; }
    public void setGrad(String grad) { this.grad = grad; }
}
