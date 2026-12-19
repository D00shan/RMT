package controller;

import common.net.Method;
import common.net.Request;
import common.net.Response;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.net.Socket;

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

    public boolean healthcheck() {
        try {
            var res = sendRequest(Method.HEALTHCHECK, null);

            return res.isValid();
        } catch (Exception e) {
            return false;
        }
    }
}
