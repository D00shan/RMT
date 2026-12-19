package thread;

import common.net.Request;
import common.net.Response;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {
    final private Socket socket;

    public ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
    }

    @Override
    public void run() {

        try(socket;
            var sout = new ObjectOutputStream(socket.getOutputStream());
            var sin = new ObjectInputStream(socket.getInputStream())) {
            while (true) {
                Request req = (Request) sin.readObject();

                sout.writeObject(new Response("HEALTHY"));
                sout.flush();
                sout.reset();
            }
        } catch (EOFException e) {
            System.out.println("A client has disconnected");
        } catch (ClassNotFoundException | IOException e) {
            throw new RuntimeException(e);
        }
    }
}
