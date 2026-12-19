package main;

import controller.Controller;
import ui.MainForm;

import java.io.IOException;
import java.net.Socket;

class ClientMain {
    static void main() throws IOException {
        Controller.INSTANCE.setSocket(new Socket("localhost", 9000));

        (new MainForm()).init();
    }
}