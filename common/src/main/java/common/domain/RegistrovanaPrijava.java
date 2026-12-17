package common.domain;

import java.time.LocalDateTime;

public class RegistrovanaPrijava extends Prijava {
    private StartPaket startPaket;
    private Korisnik korisnik;

    public RegistrovanaPrijava(Long prijavaID, Integer startniBroj, Velicina velicinaMajice, LocalDateTime datumPrijave, Trka trka, StartPaket startPaket, Korisnik korisnik) {
        super(prijavaID, startniBroj, velicinaMajice, datumPrijave, trka);
        this.startPaket = startPaket;
        this.korisnik = korisnik;
    }

    public StartPaket getStartPaket() {
        return startPaket;
    }

    public void setStartPaket(StartPaket startPaket) {
        this.startPaket = startPaket;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public void setKorisnik(Korisnik korisnik) {
        this.korisnik = korisnik;
    }

    @Override
    public boolean getStartnina() {
        long age = korisnik.getGradjanin().getStarost(getTrka().getVremeOdrzavanja());

        return startninaFromAge(age);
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
