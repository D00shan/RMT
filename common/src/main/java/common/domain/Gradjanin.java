package common.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public class Gradjanin {
    private JMBG jmbg;
    private String ime;
    private String prezime;

    public Gradjanin(JMBG jmbg, String ime, String prezime) {
        this.jmbg = Objects.requireNonNull(jmbg, "jmbg");
        this.ime = Validacija.tekst(ime, "ime");
        this.prezime = Validacija.tekst(prezime, "prezime");
    }

    public JMBG getJmbg() {
        return jmbg;
    }

    public void setJmbg(JMBG jmbg) {
        this.jmbg = Objects.requireNonNull(jmbg, "jmbg");
    }

    public String getIme() {
        return ime;
    }

    public void setIme(String ime) {
        this.ime = Validacija.tekst(ime, "ime");
    }

    public String getPrezime() {
        return prezime;
    }

    public void setPrezime(String prezime) {
        this.prezime = Validacija.tekst(prezime, "prezime");
    }

    public LocalDate getRodjendan() {
        return jmbg.getRodjendan();
    }

    public long getStarost(LocalDateTime date) {
        return ChronoUnit.YEARS.between(getRodjendan(), date.toLocalDate());
    }
}
