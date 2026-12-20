package ui;

import controller.Controller;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class MainForm {
    private JButton healthcheckBtn;
    private JPanel mainPanel;
    private JButton trkeBtn;
    private JFrame parent;

    public MainForm() {
        initComponents();
    }

    private void initComponents() {
        healthcheckBtn.addActionListener(this::healthCheckHandler);
        trkeBtn.addActionListener(this::trkeHandler);
    }

    private void healthCheckHandler(ActionEvent actionEvent) {
        var healthy = Controller.INSTANCE.healthcheck();

        if(healthy) {
            JOptionPane.showMessageDialog(parent, "Service is healthy");
        } else {
            JOptionPane.showMessageDialog(parent, "Service is not healthy", "ERROR" ,JOptionPane.ERROR_MESSAGE);
        }
    }

    private void trkeHandler(ActionEvent actionEvent) {
        try {
            var tf = new TrkeForm(parent);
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
    }
}
