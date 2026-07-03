package hr.radovan.springboot.web;

import hr.radovan.springboot.model.Korisnik;
import hr.radovan.springboot.servis.KorisnikServis;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Web controller — Thymeleaf pogledi. Identičan kao u Spring MVC verziji
 * (Boot ne mijenja controllere). PUT/DELETE iz HTML formi rade preko
 * HiddenHttpMethodFilter (uključen u application.properties).
 */
@Controller
@RequestMapping("/korisnici")
public class KorisnikController {

    private final KorisnikServis servis;

    public KorisnikController(KorisnikServis servis) {
        this.servis = servis;
    }

    @GetMapping
    public String popis(Model model, Principal principal) {
        model.addAttribute("korisnici", servis.dohvatiSve());
        model.addAttribute("trenutniKorisnik", principal != null ? principal.getName() : "gost");
        return "korisnici";
    }

    @GetMapping("/novi")
    public String obrazacNovi(Model model) {
        model.addAttribute("korisnik", new Korisnik());
        return "dodaj";
    }

    @PostMapping
    public String spremi(@ModelAttribute Korisnik korisnik) {
        servis.spremi(korisnik);
        return "redirect:/korisnici";
    }

    @GetMapping("/{id}/uredi")
    public String obrazacUredi(@PathVariable Long id, Model model) {
        model.addAttribute("korisnik", servis.dohvati(id).orElseThrow());
        return "uredi";
    }

    @PutMapping("/{id}")
    public String azuriraj(@PathVariable Long id, @ModelAttribute Korisnik korisnik) {
        servis.azuriraj(id, korisnik);
        return "redirect:/korisnici";
    }

    @DeleteMapping("/{id}")
    public String obrisi(@PathVariable Long id) {
        servis.obrisi(id);
        return "redirect:/korisnici";
    }
}
