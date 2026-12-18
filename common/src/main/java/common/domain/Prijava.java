package common.domain;

import java.io.Serializable;
import java.time.LocalDateTime;

public abstract class Prijava implements Serializable {
    private Long prijavaID;
    private Integer startniBroj;
    private Velicina velicinaMajice;
    private LocalDateTime datumPrijave;
    private Trka trka;

    public Prijava(Long prijavaID, Integer startniBroj, Velicina velicinaMajice, LocalDateTime datumPrijave, Trka trka) {
        this.prijavaID = prijavaID;
        this.startniBroj = startniBroj;
        this.velicinaMajice = velicinaMajice;
        this.datumPrijave = datumPrijave;
        this.trka = trka;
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
        this.startniBroj = startniBroj;
    }

    public Velicina getVelicinaMajice() {
        return velicinaMajice;
    }

    public void setVelicinaMajice(Velicina velicinaMajice) {
        this.velicinaMajice = velicinaMajice;
    }

    public LocalDateTime getDatumPrijave() {
        return datumPrijave;
    }

    public void setDatumPrijave(LocalDateTime datumPrijave) {
        this.datumPrijave = datumPrijave;
    }

    public Trka getTrka() {
        return trka;
    }

    public void setTrka(Trka trka) {
        this.trka = trka;
    }

    public boolean getStartnina() {
        long age = getGradjanin().getStarost(trka.getVremeOdrzavanja());

        return age >= 18 && age <= 70;
    }

    public StatusPrijave getStatus(LocalDateTime moment) {
        if (!moment.isBefore(trka.getVremeOdrzavanja()))
            return StatusPrijave.ZAVRSENA;

        if (!trka.isPrijavaOtvorena(moment))
            return StatusPrijave.ZAKLJUCANA;

        return StatusPrijave.U_OBRADI;
    }

    public abstract Gradjanin getGradjanin();

    public abstract Email getEmail();
}
