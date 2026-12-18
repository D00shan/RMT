package common.domain;

import java.io.Serializable;

public class Korisnik implements Serializable {
    private Long korisnikID;
    private String username;
    private String password;
    private Email email;
    private Gradjanin gradjanin;

    public Korisnik(Long korisnikID, String username, String password, Email email, Gradjanin gradjanin) {
        this.korisnikID = korisnikID;
        this.username = username;
        this.password = password;
        this.email = email;
        this.gradjanin = gradjanin;
    }

    public Long getKorisnikID() {
        return korisnikID;
    }

    public void setKorisnikID(Long korisnikID) {
        this.korisnikID = korisnikID;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        this.email = email;
    }

    public Gradjanin getGradjanin() {
        return gradjanin;
    }

    public void setGradjanin(Gradjanin gradjanin) {
        this.gradjanin = gradjanin;
    }
}
