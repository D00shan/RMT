package common.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class Trka {
    private Long trkaID;
    private String naziv;
    private LocalDateTime vremeOdrzavanja;
    private Integer maxMesta;

    private static Integer proveriMaxMesta(Integer maxMesta) {
        if (maxMesta == null || maxMesta <= 0) {
            throw new IllegalArgumentException("MaxMesta must be a positive number");
        }
        return maxMesta;
    }

    public Trka(Integer maxMesta, LocalDateTime vremeOdrzavanja, String naziv, Long trkaID) {
        this.maxMesta = proveriMaxMesta(maxMesta);
        this.vremeOdrzavanja = Objects.requireNonNull(vremeOdrzavanja, "vremeOdrzavanja");
        this.naziv = Validacija.tekst(naziv, "naziv");
        this.trkaID = trkaID;
    }

    public Long getTrkaID() {
        return trkaID;
    }

    public void setTrkaID(Long trkaID) {
        this.trkaID = trkaID;
    }

    public String getNaziv() {
        return naziv;
    }

    public void setNaziv(String naziv) {
        this.naziv = Validacija.tekst(naziv, "naziv");
    }

    public LocalDateTime getVremeOdrzavanja() {
        return vremeOdrzavanja;
    }

    public void setVremeOdrzavanja(LocalDateTime vremeOdrzavanja) {
        this.vremeOdrzavanja = Objects.requireNonNull(vremeOdrzavanja, "vremeOdrzavanja");
    }

    public Integer getMaxMesta() {
        return maxMesta;
    }

    public void setMaxMesta(Integer maxMesta) {
        this.maxMesta = proveriMaxMesta(maxMesta);
    }

    public boolean isPrijavaOtvorena(LocalDateTime vreme) {
        return !vreme.isAfter(vremeOdrzavanja.minusHours(48));
    }
}
