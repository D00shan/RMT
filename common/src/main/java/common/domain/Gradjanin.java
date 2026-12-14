package common.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

public class Gradjanin {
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

    int

    public LocalDate getRodjendan() {
        var jmbgString = jmbg.toString();

        int day = Integer.parseInt(jmbgString.substring(0,2));
        int month = Integer.parseInt(jmbgString.substring(2, 4));
        int year = Integer.parseInt(jmbgString.substring(4, 7));
        year = year >= 900 ? year + 1000 : year + 2000;

        return LocalDate.of(year, month, day);
    }

    public long getStarost(LocalDateTime date) {
        var rodjendan = getRodjendan();

        return ChronoUnit.YEARS.between(rodjendan, date);
    }
}
