package controller;

import common.domain.*;
import common.dto.IzmenaPrijaveDTO;
import common.dto.LoginDTO;
import common.dto.NovaPrijavaDTO;
import common.dto.PretragaPrijavaDTO;
import common.dto.TrkaDTO;
import common.net.Request;
import common.net.Response;
import db.DatabaseBroker;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public enum Controller {
    INSTANCE;
    private DatabaseBroker dbbr = DatabaseBroker.INSTANCE;

    public Response healthcheck(Request req) {
        return new Response("Konekcija sa serverom usepsno uspostavljena");
    }

    public Response getTrke() throws Exception {
        List<TrkaDTO> trke = dbbr.executeTransaction(dbbr::getAllTrka);

        return new Response((Serializable) trke);
    }

    public Response postPrijava(Request req, Korisnik korisnik) throws Exception {
        if (!(req.getBody() instanceof NovaPrijavaDTO data) || (korisnik == null && data.gradjanin() == null))
            return new Response(new IllegalArgumentException("Nedostaju podaci o građaninu."));

        if (data.startPaket() == null)
            return new Response(new IllegalArgumentException("Izaberite startni paket."));
        if (korisnik == null && data.startPaket() != StartPaket.OBICAN)
            return new Response(new IllegalArgumentException("Za VIP startni paket morate biti prijavljeni."));

        Gradjanin uneti = korisnik == null ? data.gradjanin() : korisnik.getGradjanin();
        if (uneti.getIme() == null || uneti.getPrezime() == null || uneti.getIme().isBlank()
                || uneti.getPrezime().isBlank() || data.velicinaMajice() == null)
            return new Response(new IllegalArgumentException("Unesite ime i prezime i izaberite veličinu majice."));

        JMBG jmbg;
        Email email;
        if (korisnik == null) {
            String broj = uneti.getJmbg() == null ? null : uneti.getJmbg().toString();
            String adresa = data.email() == null ? null : data.email().toString();
            try {
                jmbg = new JMBG(broj == null ? "" : broj.strip());
                email = new Email(adresa == null ? "" : adresa.strip());
            } catch (IllegalArgumentException e) {
                return new Response(new IllegalArgumentException("Neispravan format JMBG-a ili e-mail adrese."));
            }
        } else {
            jmbg = uneti.getJmbg();
            email = korisnik.getEmail();
        }

        try {
            Prijava potvrda = dbbr.executeTransaction(() -> {
                Gradjanin gradjanin = uneti;
                if (korisnik == null) {
                    gradjanin = dbbr.getGradjanin(jmbg);
                    if (gradjanin == null || !gradjanin.getIme().equalsIgnoreCase(uneti.getIme().strip())
                            || !gradjanin.getPrezime().equalsIgnoreCase(uneti.getPrezime().strip()))
                        throw new IllegalArgumentException("Ime, prezime i JMBG ne odgovaraju podacima iz baze građana.");
                }

                LocalDateTime sada = LocalDateTime.now();
                Trka trka = proveriTrku(data.trkaID(), data.startPaket(), jmbg, sada, null);
                int startniBroj = dbbr.getSledeciStartniBroj(data.trkaID());
                if (korisnik != null) {
                    var prijava = new RegistrovanaPrijava(null, startniBroj, data.velicinaMajice(),
                            sada, trka, data.startPaket(), korisnik);
                    dbbr.insertRegistrovanaPrijava(prijava);
                    return prijava;
                }

                var prijava = new AnonimnaPrijava(null, startniBroj,
                        data.velicinaMajice(), sada, trka, email, gradjanin);
                dbbr.insertAnonimnaPrijava(prijava);
                return prijava;
            });
            return new Response(potvrda);
        } catch (IllegalArgumentException e) {
            return new Response(e);
        }
    }

    private Trka proveriTrku(long trkaID, StartPaket paket, JMBG jmbg, LocalDateTime sada,
                             Long izuzetaPrijavaID) throws SQLException {
        TrkaDTO izabrana = dbbr.getAllTrka(izuzetaPrijavaID).stream()
                .filter(t -> t.trka().getTrkaID() == trkaID)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Trka ne postoji."));
        Trka trka = izabrana.trka();
        if (!trka.isPrijavaOtvorena(sada))
            throw new IllegalArgumentException("Rok za prijavu na izabranu trku je istekao.");
        if (!izabrana.imaMesta(paket))
            throw new IllegalArgumentException("Nema slobodnih mesta za izabrani startni paket.");
        if (dbbr.imaPrijavu(jmbg, trka.getVremeOdrzavanja().toLocalDate(), izuzetaPrijavaID))
            throw new IllegalArgumentException("Već ste prijavljeni za trku tog dana.");
        return trka;
    }

    public Response putPrijava(Request req, Korisnik korisnik) throws Exception {
        if (korisnik == null)
            return new Response(new IllegalArgumentException("Morate biti prijavljeni da biste izmenili prijavu."));
        if (!(req.getBody() instanceof IzmenaPrijaveDTO data)
                || data.velicinaMajice() == null || data.startPaket() == null)
            return new Response(new IllegalArgumentException("Izaberite trku, veličinu majice i startni paket."));

        try {
            dbbr.executeTransaction(() -> {
                JMBG jmbg = korisnik.getGradjanin().getJmbg();
                RegistrovanaPrijava prijava = proveriPrijavu(data.prijavaID(), korisnik);
                LocalDateTime sada = LocalDateTime.now();
                Trka trka = proveriTrku(data.trkaID(), data.startPaket(), jmbg, sada, data.prijavaID());
                if (prijava.getTrka().getTrkaID() != data.trkaID())
                    prijava.setStartniBroj(dbbr.getSledeciStartniBroj(data.trkaID()));
                prijava.setTrka(trka);
                prijava.setVelicinaMajice(data.velicinaMajice());
                prijava.setStartPaket(data.startPaket());
                dbbr.updateRegistrovanaPrijava(prijava);
                return null;
            });
            return new Response("Prijava je uspešno izmenjena.");
        } catch (IllegalArgumentException e) {
            return new Response(e);
        }
    }

    public Response deletePrijava(Request req, Korisnik korisnik) throws Exception {
        if (korisnik == null)
            return new Response(new IllegalArgumentException("Morate biti prijavljeni da biste otkazali prijavu."));
        if (!(req.getBody() instanceof Long prijavaID) || prijavaID <= 0)
            return new Response(new IllegalArgumentException("Neispravan ID prijave."));

        try {
            dbbr.executeTransaction(() -> {
                proveriPrijavu(prijavaID, korisnik);
                dbbr.deletePrijava(prijavaID);
                return null;
            });
            return new Response("Prijava je uspešno otkazana.");
        } catch (IllegalArgumentException e) {
            return new Response(e);
        }
    }

    private RegistrovanaPrijava proveriPrijavu(long prijavaID, Korisnik korisnik) throws SQLException {
        RegistrovanaPrijava prijava = dbbr.getPrijave(korisnik.getGradjanin().getJmbg(), korisnik.getEmail()).stream()
                .filter(p -> p.getPrijavaID() == prijavaID && p instanceof RegistrovanaPrijava)
                .map(RegistrovanaPrijava.class::cast)
                .filter(p -> p.getKorisnik().getKorisnikID().equals(korisnik.getKorisnikID()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Prijava nije dostupna."));

        if (prijava.getStatus(LocalDateTime.now()) != StatusPrijave.U_OBRADI)
            throw new IllegalArgumentException("Rok za izmenu ili otkazivanje prijave je istekao.");
        return prijava;
    }

    public Korisnik login(Request req) throws Exception {
        if (!(req.getBody() instanceof LoginDTO data)
                || data.username() == null || data.username().isBlank()
                || data.password() == null || data.password().isBlank())
            throw new IllegalArgumentException("Popunite sva polja.");

        String username = data.username().strip();
        Korisnik korisnik = dbbr.executeTransaction(() -> dbbr.getKorisnik(username, data.password()));
        if (korisnik == null)
            throw new IllegalArgumentException("Pogrešno korisničko ime ili lozinka.");

        return korisnik;
    }

    public Response register(Request req) throws Exception {
        if (!(req.getBody() instanceof Korisnik korisnik) || korisnik.getGradjanin() == null)
            return new Response(new IllegalArgumentException("Nedostaju podaci za registraciju."));

        Gradjanin uneti = korisnik.getGradjanin();
        if (korisnik.getUsername() == null || korisnik.getUsername().isBlank()
                || korisnik.getPassword() == null || korisnik.getPassword().isBlank()
                || uneti.getIme() == null || uneti.getIme().isBlank()
                || uneti.getPrezime() == null || uneti.getPrezime().isBlank()
                || uneti.getJmbg() == null || korisnik.getEmail() == null)
            return new Response(new IllegalArgumentException("Popunite sva polja."));

        String broj = uneti.getJmbg().toString();
        String adresa = korisnik.getEmail().toString();
        JMBG jmbg;
        Email email;
        try {
            jmbg = new JMBG(broj == null ? "" : broj.strip());
            email = new Email(adresa == null ? "" : adresa.strip());
        } catch (IllegalArgumentException e) {
            return new Response(new IllegalArgumentException("Neispravan format JMBG-a ili e-mail adrese."));
        }

        String username = korisnik.getUsername().strip();
        String password = korisnik.getPassword();
        try {
            dbbr.executeTransaction(() -> {
                Gradjanin gradjanin = dbbr.getGradjanin(jmbg);
                if (gradjanin == null || !gradjanin.getIme().equalsIgnoreCase(uneti.getIme().strip())
                        || !gradjanin.getPrezime().equalsIgnoreCase(uneti.getPrezime().strip()))
                    throw new IllegalArgumentException("Ime, prezime i JMBG ne odgovaraju podacima iz baze građana.");

                if (dbbr.postojiUsername(username))
                    throw new IllegalArgumentException("Korisničko ime je već zauzeto.");
                if (dbbr.postojiKorisnik(jmbg))
                    throw new IllegalArgumentException("Korisnik sa ovim JMBG-om je već registrovan.");

                dbbr.insertKorisnik(new Korisnik(null, username, password, email, gradjanin));
                return null;
            });
            return new Response("Uspešno ste se registrovali.");
        } catch (IllegalArgumentException e) {
            return new Response(e);
        }
    }

    public Response getPrijave(Request req) throws Exception {
        PretragaPrijavaDTO pretraga = (PretragaPrijavaDTO) req.getBody();
        JMBG jmbg = new JMBG(pretraga.jmbg());
        Email email = new Email(pretraga.email());

        List<Prijava> prijave = dbbr.executeTransaction(() -> dbbr.getPrijave(jmbg, email));

        return new Response((Serializable) prijave);
    }
}
