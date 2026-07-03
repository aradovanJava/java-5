package hr.radovan.springboot.repozitorij.jpa;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * JPA entitet — mapira tablicu KORISNIK preko Hibernatea.
 *
 * VAŽNO: ovdje koristimo JPA anotacije (jakarta.persistence.*). Zahvaljujući
 * "strict" detekciji Spring Data modula, entitet s @Entity pripada JPA modulu,
 * a klasa s @Table(org.springframework.data.relational...) pripada Data JDBC
 * modulu — pa oba mogu koegzistirati na classpathu bez sukoba.
 */
@Entity
@Table(name = "korisnik")
public class KorisnikEntitet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String ime;
    private String email;
    private String grad;

    public KorisnikEntitet() {
    }

    public KorisnikEntitet(Long id, String ime, String email, String grad) {
        this.id = id;
        this.ime = ime;
        this.email = email;
        this.grad = grad;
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
