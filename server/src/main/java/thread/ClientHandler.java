package thread;

import common.net.Request;
import common.net.Response;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ObjectOutputStream sout;
    private ObjectInputStream sin;

    public ClientHandler(Socket socket) throws IOException {
        this.socket = socket;

        sout = new ObjectOutputStream(socket.getOutputStream());
        sin = new ObjectInputStream(socket.getInputStream());
    }

    @Override
    public void run() {
        while (true) {
            try {
                Request req = (Request) sin.readObject();

                sout.writeObject(new Response("HEALTHY"));
                sout.flush();
            } catch (EOFException e) {
                System.out.println("A client has disconnected");
                break;
            } catch (ClassNotFoundException | IOException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
