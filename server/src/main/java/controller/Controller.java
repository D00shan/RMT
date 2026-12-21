package controller;

import common.domain.Email;
import common.domain.JMBG;
import common.dto.PretragaPrijavaDTO;
import common.dto.PrijavaDTO;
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

    public Response getPrijave(Request req) throws Exception {
        PretragaPrijavaDTO pretraga = (PretragaPrijavaDTO) req.getBody();
        JMBG jmbg = new JMBG(pretraga.jmbg());
        Email email = new Email(pretraga.email());

        List<PrijavaDTO> prijave = dbbr.executeTransaction(() -> dbbr.getPrijave(jmbg, email));

        return new Response((Serializable) prijave);
    }
}
