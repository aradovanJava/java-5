package hr.radovan.springboot.repozitorij.jdbctemplate;

import hr.radovan.springboot.model.Korisnik;
import hr.radovan.springboot.repozitorij.KorisnikRepozitorij;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

/**
 * ADAPTER 1 — Spring JdbcTemplate.
 *
 * Aktivira se kada je:  app.repozitorij = jdbc-template
 *
 * Najniža razina: ručno pišemo SQL i ručno mapiramo redak -> objekt (RowMapper).
 * Maksimalna kontrola, nula "magije" — ali i najviše ponavljajućeg koda.
 */
@Repository
@ConditionalOnProperty(name = "app.repozitorij", havingValue = "jdbc-template")
public class JdbcTemplateKorisnikRepozitorij implements KorisnikRepozitorij {

    private final JdbcTemplate jdbc;
    private final JdbcTemplateStanUMorhuRepozitorij stanUMorhuRepozitorij;

    /** Redak baze -> domenski objekt. */
    private static final RowMapper<Korisnik> MAPER = (rs, redniBroj) -> new Korisnik(
            rs.getLong("id"),
            rs.getString("ime"),
            rs.getString("email"),
            rs.getString("grad")
    );



    public JdbcTemplateKorisnikRepozitorij(JdbcTemplate jdbc, JdbcTemplateStanUMorhuRepozitorij jdbcTemplateStanUMorhuRepozitorij) {
        this.jdbc = jdbc;
        this.stanUMorhuRepozitorij = jdbcTemplateStanUMorhuRepozitorij;
    }

    @Override
    public List<Korisnik> dohvatiSve() {
        return jdbc.query("SELECT id, ime, email, grad FROM korisnik ORDER BY id", new RowMapper<Korisnik>() {

            public Korisnik mapRow(ResultSet rs, int rowNum) throws SQLException {
                Korisnik korisnik = new Korisnik();
                Long korisnikId = rs.getLong("id");
                korisnik.setId(korisnikId);
                korisnik.setIme(rs.getString("ime"));
                korisnik.setEmail(rs.getString("email"));
                korisnik.setGrad(rs.getString("grad"));
                korisnik.setStanovi(stanUMorhuRepozitorij.dohvatiSveStanoveUMorhuZaKorisnika(korisnikId));
                return korisnik;
            }
        });
    }

    @Override
    public Optional<Korisnik> dohvatiPoId(Long id) {
        return jdbc.query("SELECT id, ime, email, grad FROM korisnik WHERE id = ?", MAPER, id)
                .stream().findFirst();
    }

    @Override
    public Korisnik spremi(Korisnik k) {
        if (k.getId() == null) {
            // INSERT + dohvat generiranog ključa
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO korisnik (ime, email, grad) VALUES (?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS);
                ps.setString(1, k.getIme());
                ps.setString(2, k.getEmail());
                ps.setString(3, k.getGrad());
                return ps;
            }, keyHolder);
            k.setId(keyHolder.getKey().longValue());
        } else {
            // UPDATE
            jdbc.update("UPDATE korisnik SET ime = ?, email = ?, grad = ? WHERE id = ?",
                    k.getIme(), k.getEmail(), k.getGrad(), k.getId());
        }
        return k;
    }

    @Override
    public void obrisi(Long id) {
        jdbc.update("DELETE FROM korisnik WHERE id = ?", id);
    }

    @Override
    public List<Korisnik> dohvatiPoGradu(String grad) {
        return jdbc.query(
                "SELECT id, ime, email, grad FROM korisnik WHERE LOWER(grad) = LOWER(?) ORDER BY id",
                MAPER, grad);
    }
}
