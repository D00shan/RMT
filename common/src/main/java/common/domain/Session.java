package common.domain;

import java.io.Serializable;

public class Session implements Serializable {
    private Long sessionId;
    private Korisnik korisnik;

    public Session(Long sessionId, Korisnik korisnik) {
        this.sessionId = sessionId;
        this.korisnik = korisnik;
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
        this.korisnik = korisnik;
    }
}
