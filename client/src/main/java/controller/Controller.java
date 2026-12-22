package controller;

import common.domain.Korisnik;
import common.domain.Prijava;
import common.dto.IzmenaPrijaveDTO;
import common.dto.LoginDTO;
import common.dto.NovaPrijavaDTO;
import common.dto.PretragaPrijavaDTO;
import common.dto.TrkaDTO;
import common.exceptions.ConnectionException;
import common.net.Method;
import common.net.Request;
import common.net.Response;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;
import java.util.List;

public enum Controller {
    INSTANCE;

    private Socket socket;
    private ObjectOutputStream sout;
    private ObjectInputStream sin;

    private synchronized Response sendRequest(Method method, Serializable body) throws ConnectionException {
        Request req = new Request(method, body);
        try {
            sout.writeObject(req);
            sout.flush();
            sout.reset();

            return (Response) sin.readObject();
        } catch (IOException | ClassNotFoundException e) {
            try {
                socket.close();
            } catch (IOException ex) {
                e.addSuppressed(ex);
            }

            throw new ConnectionException(e);
        }
    }

    public void setSocket(Socket socket) throws IOException {
        this.socket = socket;

        this.socket.setSoTimeout(5000);

        sout = new ObjectOutputStream(socket.getOutputStream());
        sin = new ObjectInputStream(socket.getInputStream());

    }

    public String healthcheck() throws ConnectionException {
        var res = sendRequest(Method.HEALTHCHECK, null);

        if (!res.isValid())
            throw new ConnectionException(
                    "Konekcija nije uspešno uspostavljena"
            );

        return (String) res.getBody();
    }

    public List<TrkaDTO> getTrke() throws ConnectionException {
        Response res = sendRequest(Method.GET_TRKE, null);

        if(!res.isValid())
            throw new RuntimeException(res.getException());

        return (List<TrkaDTO>) res.getBody();
    }

    public Prijava postPrijava(NovaPrijavaDTO prijava) throws ConnectionException {
        Response res = sendRequest(Method.POST_PRIJAVA, prijava);
        if (res.getException() instanceof IllegalArgumentException e)
            throw e;
        if (!res.isValid())
            throw new RuntimeException(res.getException());

        return (Prijava) res.getBody();
    }

    public String putPrijava(IzmenaPrijaveDTO prijava) throws ConnectionException {
        Response res = sendRequest(Method.PUT_PRIJAVA, prijava);
        if (res.getException() instanceof IllegalArgumentException e)
            throw e;
        if (!res.isValid())
            throw new RuntimeException(res.getException());

        return (String) res.getBody();
    }

    public String deletePrijava(Long prijavaID) throws ConnectionException {
        Response res = sendRequest(Method.DELETE_PRIJAVA, prijavaID);
        if (res.getException() instanceof IllegalArgumentException e)
            throw e;
        if (!res.isValid())
            throw new RuntimeException(res.getException());

        return (String) res.getBody();
    }

    public Korisnik login(LoginDTO data) throws ConnectionException {
        Response res = sendRequest(Method.LOGIN, data);
        if (res.getException() instanceof IllegalArgumentException e)
            throw e;
        if (!res.isValid())
            throw new RuntimeException(res.getException());

        return (Korisnik) res.getBody();
    }

    public String register(Korisnik korisnik) throws ConnectionException {
        Response res = sendRequest(Method.REGISTER, korisnik);
        if (res.getException() instanceof IllegalArgumentException e)
            throw e;
        if (!res.isValid())
            throw new RuntimeException(res.getException());

        return (String) res.getBody();
    }

    public List<Prijava> getPrijave(String jmbg, String email) throws ConnectionException {
        Response res = sendRequest(Method.GET_PRIJAVE, new PretragaPrijavaDTO(jmbg, email));

        if (!res.isValid())
            throw new RuntimeException(res.getException());

        return (List<Prijava>) res.getBody();
    }
}
