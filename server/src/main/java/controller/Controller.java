package controller;

import common.domain.*;
import common.dto.NovaPrijavaDTO;
import common.dto.PretragaPrijavaDTO;
import common.dto.PrijavaDTO;
import common.dto.TrkaDTO;
import common.net.Request;
import common.net.Response;
import db.DatabaseBroker;

import java.io.Serializable;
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

    public Response postPrijava(Request req) throws Exception {
        if (!(req.getBody() instanceof NovaPrijavaDTO data) || data.gradjanin() == null)
            return new Response(new IllegalArgumentException("Nedostaju podaci o građaninu."));

        Gradjanin uneti = data.gradjanin();
        if (uneti.getIme() == null || uneti.getPrezime() == null || uneti.getIme().isBlank()
                || uneti.getPrezime().isBlank() || data.velicinaMajice() == null)
            return new Response(new IllegalArgumentException("Unesite ime i prezime i izaberite veličinu majice."));

        String broj = uneti.getJmbg() == null ? null : uneti.getJmbg().toString();
        String adresa = data.email() == null ? null : data.email().toString();
        JMBG jmbg;
        Email email;
        try {
            jmbg = new JMBG(broj == null ? "" : broj.strip());
            email = new Email(adresa == null ? "" : adresa.strip());
        } catch (IllegalArgumentException e) {
            return new Response(new IllegalArgumentException("Neispravan format JMBG-a ili e-mail adrese."));
        }

        try {
            AnonimnaPrijava potvrda = dbbr.executeTransaction(() -> {
                Gradjanin gradjanin = dbbr.getGradjanin(jmbg);
                if (gradjanin == null || !gradjanin.getIme().equalsIgnoreCase(uneti.getIme().strip())
                        || !gradjanin.getPrezime().equalsIgnoreCase(uneti.getPrezime().strip()))
                    throw new IllegalArgumentException("Ime, prezime i JMBG ne odgovaraju podacima iz baze građana.");

                TrkaDTO izabrana = dbbr.getAllTrka().stream()
                        .filter(t -> t.trka().getTrkaID() == data.trkaID())
                        .findFirst().orElseThrow(() -> new IllegalArgumentException("Trka ne postoji."));
                Trka trka = izabrana.trka();
                LocalDateTime sada = LocalDateTime.now();
                if (!trka.isPrijavaOtvorena(sada))
                    throw new IllegalArgumentException("Rok za prijavu je istekao.");
                if (izabrana.brojSlobodnihMesta() <= 0)
                    throw new IllegalArgumentException("Nema slobodnih mesta.");
                if (dbbr.imaPrijavu(jmbg, trka.getVremeOdrzavanja().toLocalDate()))
                    throw new IllegalArgumentException("Već ste prijavljeni za trku tog dana.");

                var prijava = new AnonimnaPrijava(null, dbbr.getSledeciStartniBroj(data.trkaID()),
                        data.velicinaMajice(), sada, trka, email, gradjanin);
                dbbr.insertAnonimnaPrijava(prijava);
                return prijava;
            });
            return new Response(potvrda);
        } catch (IllegalArgumentException e) {
            return new Response(e);
        }
    }

    public Response getPrijave(Request req) throws Exception {
        PretragaPrijavaDTO pretraga = (PretragaPrijavaDTO) req.getBody();
        JMBG jmbg = new JMBG(pretraga.jmbg());
        Email email = new Email(pretraga.email());

        List<PrijavaDTO> prijave = dbbr.executeTransaction(() -> dbbr.getPrijave(jmbg, email));

        return new Response((Serializable) prijave);
    }
}
