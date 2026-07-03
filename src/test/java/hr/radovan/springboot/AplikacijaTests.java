package hr.radovan.springboot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Osnovni test: provjerava da se Spring kontekst uspješno podigne
 * (sve auto-konfiguracije, beanovi i security se ispravno povežu).
 */
@SpringBootTest
class AplikacijaTests {

    @Test
    void kontekstSePodigne() {
        // ako se kontekst ne podigne, test pada
    }
}
