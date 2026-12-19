package main;

import common.net.Request;
import common.net.Response;

import java.io.*;
import java.net.ServerSocket;

class ServerMain {
    static void main() throws IOException, ClassNotFoundException {
        var ss = new ServerSocket(9000);

        System.out.println("Server listening");

        var socket = ss.accept();

        System.out.println("Connected with a client");

        var sout = new ObjectOutputStream(socket.getOutputStream());
        var sin = new ObjectInputStream(socket.getInputStream());

        Request req;

        while ((req = (Request) sin.readObject()) != null) {
            sout.writeObject(new Response("HEALTHY"));
            sout.flush();
        }
    }
}