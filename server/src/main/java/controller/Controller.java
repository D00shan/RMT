package controller;

import common.domain.*;
import common.dto.NovaPrijavaDTO;
import common.dto.PotvrdaDTO;
import java.time.LocalDateTime;
import common.dto.TrkaDTO;
import common.net.Request;
import common.net.Response;
import db.DatabaseBroker;

import java.io.Serializable;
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
        if (!(req.getBody() instanceof NovaPrijavaDTO data) || data.ime() == null || data.prezime() == null
                || data.ime().isBlank() || data.prezime().isBlank() || data.velicinaMajice() == null)
            return new Response(new IllegalArgumentException("Unesite ime i prezime i izaberite veličinu majice."));

        JMBG jmbg;
        Email email;
        try {
            jmbg = new JMBG(data.jmbg() == null ? "" : data.jmbg().strip());
            email = new Email(data.email() == null ? "" : data.email().strip());
        } catch (IllegalArgumentException e) {
            return new Response(new IllegalArgumentException("Neispravan format JMBG-a ili e-mail adrese."));
        }

        try {
            PotvrdaDTO potvrda = dbbr.executeTransaction(() -> {
                Gradjanin gradjanin = dbbr.getGradjanin(jmbg);
                if (gradjanin == null || !gradjanin.getIme().equalsIgnoreCase(data.ime().strip())
                        || !gradjanin.getPrezime().equalsIgnoreCase(data.prezime().strip()))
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
                return new PotvrdaDTO(prijava, prijava.getStartnina());
            });
            return new Response(potvrda);
        } catch (IllegalArgumentException e) {
            return new Response(e);
        }
    }
}
