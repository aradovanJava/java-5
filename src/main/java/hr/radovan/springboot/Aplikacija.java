package hr.radovan.springboot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Glavna (i jedina nova) klasa u odnosu na Spring MVC verziju.
 *
 * @SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan.
 * SpringApplication.run podiže Spring kontekst i ugrađeni (embedded) Tomcat.
 */
@SpringBootApplication
public class Aplikacija {

    public static void main(String[] args) {
        SpringApplication.run(Aplikacija.class, args);
    }
}
