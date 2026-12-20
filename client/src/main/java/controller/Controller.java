package controller;

import common.domain.Trka;
import common.exceptions.ConnectionException;
import common.net.Method;
import common.net.Request;
import common.net.Response;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.ConnectException;
import java.net.Socket;
import java.util.List;

public enum Controller {
    INSTANCE;

    private Socket socket;
    private ObjectOutputStream sout;
    private ObjectInputStream sin;

    private Response sendRequest(Method method, Serializable body) throws IOException, ConnectionException {
        Request req = new Request(method, body);
        try {
            sout.writeObject(req);
            sout.flush();
            sout.reset();

            return (Response) sin.readObject();
        } catch (IOException | ClassNotFoundException e) {
            socket.close();
            throw new ConnectionException(e);
        }
    }

    public void setSocket(Socket socket) throws IOException {
        this.socket = socket;

        this.socket.setSoTimeout(5000);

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

    public List<Trka> getTrke() throws IOException, ConnectionException {
        Response res = sendRequest(Method.GET_TRKE, null);

        if(!res.isValid())
            throw new RuntimeException(res.getException());

        return (List<Trka>) res.getBody();
    }
}
