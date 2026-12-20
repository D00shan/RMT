package controller;

import common.domain.Trka;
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

    private Response sendRequest(Method method, Serializable body) throws IOException, ClassNotFoundException {
        Request req = new Request(method, body);

        sout.writeObject(req);
        sout.flush();
        sout.reset();

        return (Response) sin.readObject();
    }

    public void setSocket(Socket socket) throws IOException {
        this.socket = socket;


        sout = new ObjectOutputStream(socket.getOutputStream());
        sin = new ObjectInputStream(socket.getInputStream());

    }

    public String healthcheck() {
        try {
            var res = sendRequest(Method.HEALTHCHECK, null);

            if(res.isValid())
                return (String) res.getBody();
            else
                throw new RuntimeException();
        } catch (Exception e) {
            throw new RuntimeException("Konekcija nije uspesno uspostavljena");
        }
    }

    public List<Trka> getTrke() throws IOException, ClassNotFoundException {
        Response res = sendRequest(Method.GET_TRKE, null);

        if(!res.isValid())
            throw new RuntimeException(res.getException());

        return (List<Trka>) res.getBody();
    }
}
