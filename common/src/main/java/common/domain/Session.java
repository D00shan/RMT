package common.domain;

import java.util.Objects;

public class Session {
    private Long sessionId;
    private Korisnik korisnik;

    public Session(Long sessionId, Korisnik korisnik) {
        this.sessionId = sessionId;
        this.korisnik = Objects.requireNonNull(korisnik, "korisnik");
    }

    public Long getSessionId() {
        return sessionId;
    }

    public void setSessionId(Long sessionId) {
        this.sessionId = sessionId;
    }

    public Korisnik getKorisnik() {
        return korisnik;
    }

    public void setKorisnik(Korisnik korisnik) {
        this.korisnik = Objects.requireNonNull(korisnik, "korisnik");
    }
}
