package common.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public abstract class Prijava {
    private Long prijavaID;
    private Integer startniBroj;
    private Velicina velicinaMajice;
    private LocalDateTime datumPrijave;
    private Trka trka;

    public Prijava(Long prijavaID, Integer startniBroj, Velicina velicinaMajice, LocalDateTime datumPrijave, Trka trka) {
        this.prijavaID = prijavaID;
        this.startniBroj = proveriStartniBroj(startniBroj);
        this.velicinaMajice = Objects.requireNonNull(velicinaMajice, "velicinaMajice");
        this.datumPrijave = Objects.requireNonNull(datumPrijave, "datumPrijave");
        this.trka = Objects.requireNonNull(trka, "trka");
    }

    public Long getPrijavaID() {
        return prijavaID;
    }

    public void setPrijavaID(Long prijavaID) {
        this.prijavaID = prijavaID;
    }

    public Integer getStartniBroj() {
        return startniBroj;
    }

    public void setStartniBroj(Integer startniBroj) {
        this.startniBroj = proveriStartniBroj(startniBroj);
    }

    public Velicina getVelicinaMajice() {
        return velicinaMajice;
    }

    public void setVelicinaMajice(Velicina velicinaMajice) {
        this.velicinaMajice = Objects.requireNonNull(velicinaMajice, "velicinaMajice");
    }

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public void setDatumPrijave(LocalDateTime datumPrijave) {
        this.datumPrijave = Objects.requireNonNull(datumPrijave, "datumPrijave");
    }

    public Trka getTrka() {
        return trka;
    }

    public void setTrka(Trka trka) {
        this.trka = Objects.requireNonNull(trka, "trka");
    }

    private static Integer proveriStartniBroj(Integer startniBroj) {
        if (startniBroj != null && startniBroj <= 0) {
            throw new IllegalArgumentException("StartniBroj must be positive when assigned");
        }
        return startniBroj;
    }

    public boolean getStartnina() {
        long starost = getGradjanin().getStarost(trka.getVremeOdrzavanja());
        return starost >= 18 && starost <= 70;
    }

    public StatusPrijave getStatus(LocalDateTime vreme) {
        if (!vreme.isBefore(trka.getVremeOdrzavanja())) {
            return StatusPrijave.ZAVRSENA;
        }
        return trka.isPrijavaOtvorena(vreme) ? StatusPrijave.U_OBRADI : StatusPrijave.ZAKLJUCANA;
    }

    public abstract Gradjanin getGradjanin();

    public abstract Email getEmail();
}
