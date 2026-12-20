package main;

import db.DatabaseBroker;
import thread.ClientHandler;

import java.io.*;
import java.net.ServerSocket;

class ServerMain {
    static void main() throws IOException, ClassNotFoundException {
        DatabaseBroker.INSTANCE.init();
        var ss = new ServerSocket(9000);

        Class.forName("org.sqlite.JDBC");

        System.out.println("Server listening");

        while(true) {
            var socket = ss.accept();

            System.out.println("Connected with a client");

            var handler = new ClientHandler(socket);

            (new Thread(handler)).start();
        }
    }
}