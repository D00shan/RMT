package thread;

import common.domain.Korisnik;
import common.net.Request;
import common.net.Response;
import controller.Controller;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.net.SocketException;

public class ClientHandler implements Runnable {
    final private Socket socket;
    private Korisnik korisnik;

    public ClientHandler(Socket socket) throws IOException {
        this.socket = socket;
    }

    private Response route(Request req) {
        try {
            return switch (req.getMethod()) {
                case HEALTHCHECK -> Controller.INSTANCE.healthcheck(req);
                case GET_PRIJAVE -> Controller.INSTANCE.getPrijave(req);
                case GET_TRKE -> Controller.INSTANCE.getTrke();
                case POST_PRIJAVA -> Controller.INSTANCE.postPrijava(req, korisnik);
                case PUT_PRIJAVA -> Controller.INSTANCE.putPrijava(req, korisnik);
                case DELETE_PRIJAVA -> Controller.INSTANCE.deletePrijava(req, korisnik);
                case LOGIN -> {
                    if (korisnik != null)
                        yield new Response(new IllegalArgumentException("Već ste prijavljeni."));

                    try {
                        korisnik = Controller.INSTANCE.login(req);
                        yield new Response(korisnik);
                    } catch (IllegalArgumentException e) {
                        yield new Response(e);
                    }
                }
                case REGISTER -> Controller.INSTANCE.register(req);
            };
        } catch (Exception e) {
            var exception = new RuntimeException(e.toString());
            exception.setStackTrace(e.getStackTrace());

            return new Response(exception);
        }
    }

    @Override
    public void run() {

        try(socket;
            var sout = new ObjectOutputStream(socket.getOutputStream());
            var sin = new ObjectInputStream(socket.getInputStream())) {
            while (true) {
                Request req = (Request) sin.readObject();

                Response res = route(req);

                sout.writeObject(res);
                sout.flush();
                sout.reset();
            }
        } catch (EOFException | SocketException e) {
            System.out.println("A client has disconnected");
        } catch (ClassNotFoundException | IOException e) {
            throw new RuntimeException(e);
        }
    }
}
