package controller;

import common.domain.Trka;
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
        var trke = dbbr.executeTransaction(() -> {
            return dbbr.getAllTrka();
        });

        return new Response((Serializable) trke);
    }
}
