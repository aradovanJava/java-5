package hr.radovan.springboot.repozitorij.datajdbc;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Spring Data JDBC "agregat" (aggregate root) — mapira tablicu KORISNIK.
 *
 * VAŽNO: anotacije su iz Spring Data svijeta, NE iz JPA:
 *   - @Id      -> org.springframework.data.annotation.Id   (NE jakarta.persistence.Id)
 *   - @Table   -> org.springframework.data.relational...   (NE jakarta.persistence.Table)
 *
 * Nema lazy-loadinga, nema dirty-checkinga, nema proxyja — čista preslika retka.
 * Mapiranje camelCase -> snake_case je automatsko; ovdje su stupci jednostavni
 * (ime, email, grad) pa nije potreban @Column.
 */
@Table("korisnik")
public class KorisnikRedak {

    @Id
    private Long id;

    private String ime;
    private String email;
    private String grad;

    public KorisnikRedak() {
    }

    public KorisnikRedak(Long id, String ime, String email, String grad) {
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
