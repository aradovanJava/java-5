package hr.radovan.springboot.repozitorij.jdbctemplate;

import hr.radovan.springboot.model.Korisnik;
import hr.radovan.springboot.repozitorij.StanUMorhuRepozitorij;
import hr.radovan.springboot.repozitorij.jpa.StanUMorhu;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@ConditionalOnProperty(name = "app.repozitorij", havingValue = "jdbc-template")
public class JdbcTemplateStanUMorhuRepozitorij implements StanUMorhuRepozitorij {

    private final JdbcTemplate jdbc;
    //private final JdbcTemplateKorisnikRepozitorij korisnikRepozitorij;

    public JdbcTemplateStanUMorhuRepozitorij(JdbcTemplate jdbc/*, JdbcTemplateKorisnikRepozitorij korisnikRepozitorij*/) {
        this.jdbc = jdbc;
        //this.korisnikRepozitorij = korisnikRepozitorij;
    }

    private static final RowMapper<StanUMorhu> MAPER = (rs, redniBroj) -> new StanUMorhu(
            rs.getLong("id"),
            rs.getString("adresa"),
            rs.getBigDecimal("vrijednost")
    );

    @Override
    public List<StanUMorhu> dohvatiSveStanoveUMorhuZaKorisnika(Long korisnikId) {
        return jdbc.query(
                "SELECT id, adresa, vrijednost FROM STAN_U_MORHU WHERE korisnik_id = ?",
                MAPER, korisnikId);
    }
}
