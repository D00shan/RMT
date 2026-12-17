package common.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class RegistrovanaPrijava extends Prijava {
    private StartPaket startPaket;
    private Korisnik korisnik;

    public RegistrovanaPrijava(Long prijavaID, Integer startniBroj, Velicina velicinaMajice, LocalDateTime datumPrijave, Trka trka, StartPaket startPaket, Korisnik korisnik) {
        super(prijavaID, startniBroj, velicinaMajice, datumPrijave, trka);
        this.startPaket = Objects.requireNonNull(startPaket, "startPaket");
        this.korisnik = Objects.requireNonNull(korisnik, "korisnik");
    }

    public StartPaket getStartPaket() {
        return startPaket;
    }

    public void setStartPaket(StartPaket startPaket) {
        this.startPaket = Objects.requireNonNull(startPaket, "startPaket");
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public void setKorisnik(Korisnik korisnik) {
        this.korisnik = Objects.requireNonNull(korisnik, "korisnik");
    }

    @Override
    public Gradjanin getGradjanin() {
        return korisnik.getGradjanin();
    }

    @Override
    public Email getEmail() {
        return korisnik.getEmail();
    }
}
