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

    public LocalDate getRodjendan() {
        var rodjendanString = jmbg.toString().substring(0, 6);

        int day = Integer.parseInt(rodjendanString.substring(0,1));
        int month = Integer.parseInt(rodjendanString.substring(2, 3));
        int year = Integer.parseInt(rodjendanString.substring(4, 6));
        year = year >= 900 ? year + 1000 : year + 2000;

        return LocalDate.of(year, month, day);
    }

    public long getStarost(LocalDateTime date) {
        var rodjendan = getRodjendan();

        return ChronoUnit.YEARS.between(rodjendan, date);
    }
}
