package hr.radovan.springboot.repozitorij.datajdbc;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

/**
 * Spring Data JDBC repozitorij — Spring sam generira implementaciju iz sučelja.
 *
 * Razlika prema JPA verziji: ovdje vlastiti upit pišemo kao SQL (@Query iz
 * paketa ...data.jdbc...), a ne kao JPQL. Spring Data JDBC je "lakši" — bez
 * persistence contexta i bez lijenog učitavanja.
 */
public interface KorisnikJdbcCrudRepo extends CrudRepository<KorisnikRedak, Long> {

    @Query("SELECT * FROM korisnik WHERE LOWER(grad) = LOWER(:grad) ORDER BY id")
    List<KorisnikRedak> pronadiPoGradu(String grad);
}
