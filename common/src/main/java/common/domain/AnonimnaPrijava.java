package common.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class AnonimnaPrijava extends Prijava {
    private Email email;
    private Gradjanin gradjanin;

    public AnonimnaPrijava(Long prijavaID, Integer startniBroj, Velicina velicinaMajice, LocalDateTime datumPrijave, Trka trka, Email email, Gradjanin gradjanin) {
        super(prijavaID, startniBroj, velicinaMajice, datumPrijave, trka);
        this.email = Objects.requireNonNull(email, "email");
        this.gradjanin = Objects.requireNonNull(gradjanin, "gradjanin");
    }

    @Override
    public Email getEmail() {
        return email;
    }

    public void setEmail(Email email) {
        this.email = Objects.requireNonNull(email, "email");
    }

    @Override
    public Gradjanin getGradjanin() {
        return gradjanin;
    }

    public void setGradjanin(Gradjanin gradjanin) {
        this.gradjanin = Objects.requireNonNull(gradjanin, "gradjanin");
    }
}
