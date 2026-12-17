package common.domain;

import java.util.Objects;

public class Korisnik {
    private Long korisnikID;
    private String username;
    private String password;
    private Email email;
    private Gradjanin gradjanin;

    public Korisnik(Long korisnikID, String username, String password, Email email, Gradjanin gradjanin) {
        this.korisnikID = korisnikID;
        this.username = Validacija.tekst(username, "username");
        this.password = Validacija.tekst(password, "password");
        this.email = Objects.requireNonNull(email, "email");
        this.gradjanin = Objects.requireNonNull(gradjanin, "gradjanin");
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
        this.username = Validacija.tekst(username, "username");
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = Validacija.tekst(password, "password");
    }

    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        this.email = Objects.requireNonNull(email, "email");
    }

    public Gradjanin getGradjanin() {
        return gradjanin;
    }

    public void setGradjanin(Gradjanin gradjanin) {
        this.gradjanin = Objects.requireNonNull(gradjanin, "gradjanin");
    }
}
