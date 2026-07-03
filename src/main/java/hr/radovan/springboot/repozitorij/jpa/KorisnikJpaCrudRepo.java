package hr.radovan.springboot.repozitorij.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Spring Data JPA repozitorij — implementaciju generira Spring, na vrhu Hibernatea.
 * Vlastiti upit izveden je iz IMENA metode (query derivation), bez ijedne linije SQL-a.
 */
public interface KorisnikJpaCrudRepo extends JpaRepository<KorisnikEntitet, Long> {

    List<KorisnikEntitet> findByGradIgnoreCase(String grad);
}
