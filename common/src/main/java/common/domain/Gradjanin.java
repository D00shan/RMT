package common.domain;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Gradjanin implements Serializable {
    private JMBG jmbg;
    private String ime;
    private String prezime;

    public Gradjanin(JMBG jmbg, String ime, String prezime) {
        this.jmbg = jmbg;
        this.ime = ime;
        this.prezime = prezime;
    }

    public JMBG getJmbg() {
        return jmbg;
    }

    public void setJmbg(JMBG jmbg) {
        this.jmbg = jmbg;
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = ime;
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = prezime;
    }

    public long getStarost(LocalDateTime date) {
        return ChronoUnit.YEARS.between(jmbg.getRodjendan(), date);
    }
}
