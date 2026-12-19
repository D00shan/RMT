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

    private Response sendRequest(Method method, Serializable body) throws IOException, ClassNotFoundException {
        Request req = new Request(method, body);

        var sout = new ObjectOutputStream(socket.getOutputStream());
        var sin = new ObjectInputStream(socket.getInputStream());

        sout.writeObject(req);
        sout.flush();

        return (Response) sin.readObject();
    }

    public void setSocket(Socket socket) {
        this.socket = socket;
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
