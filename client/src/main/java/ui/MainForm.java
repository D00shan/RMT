package ui;

import controller.Controller;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class MainForm {
    private JPanel mainPanel;
    private JButton trkeBtn;
    private JFrame parent;

    public MainForm() {
        initComponents();
    }

    private void initComponents() {
        trkeBtn.addActionListener(this::trkeHandler);
    }

    private void healthCheckHandler() {
        try {
            var msg = Controller.INSTANCE.healthcheck();

            JOptionPane.showMessageDialog(parent, msg);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            parent.dispose();
        }
    }

    private void trkeHandler(ActionEvent actionEvent) {
        try {
            var tf = new TrkeForm(parent, Controller.INSTANCE.getTrke());
            tf.init();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "Došlo je do greške pri traženju podataka", "ERROR" ,JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public void init() {
        var frame = new JFrame("Main Form");

        parent = frame;

        frame.setContentPane(mainPanel);

        frame.setVisible(true);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.setSize(200, 100);

        healthCheckHandler();
    }
}
