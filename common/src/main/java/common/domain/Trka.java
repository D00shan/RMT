package common.domain;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Trka implements Serializable {
    private Long trkaID;
    private String naziv;
    private LocalDateTime vremeOdrzavanja;
    private Integer maxMesta;

    private void maxMestaCheck(int maxMesta) {
        if(maxMesta <= 0) {
            throw new IllegalArgumentException("MaxMesta must be a positive number");
        }
    }

    public Trka(Integer maxMesta, LocalDateTime vremeOdrzavanja, String naziv, Long trkaID) {

        maxMestaCheck(maxMesta);

        this.maxMesta = maxMesta;
        this.vremeOdrzavanja = vremeOdrzavanja;
        this.naziv = naziv;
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
        this.naziv = naziv;
    }

    public LocalDateTime getVremeOdrzavanja() {
        return vremeOdrzavanja;
    }

    public void setVremeOdrzavanja(LocalDateTime vremeOdrzavanja) {
        this.vremeOdrzavanja = vremeOdrzavanja;
    }

    public Integer getMaxMesta() {
        return maxMesta;
    }

    public void setMaxMesta(Integer maxMesta) {
        maxMestaCheck(maxMesta);
        this.maxMesta = maxMesta;
    }

    public boolean isPrijavaOtvorena(LocalDateTime moment) {
        return !moment.isAfter(vremeOdrzavanja.minusHours(48));
    }
}
