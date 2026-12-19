package ui;

import controller.Controller;

import javax.swing.*;
import java.awt.event.ActionEvent;

public class MainForm {
    private JButton healthcheckBtn;
    private JPanel mainPanel;
    private JFrame parent;

    public MainForm() {
        initComponents();
    }

    private void initComponents() {
        healthcheckBtn.addActionListener(this::healthCheckHandler);
    }

    private void healthCheckHandler(ActionEvent actionEvent) {
        var healthy = Controller.INSTANCE.healthcheck();

        if(healthy) {
            JOptionPane.showMessageDialog(parent, "Service is healthy");
        } else {
            JOptionPane.showMessageDialog(parent, "Service is not healthy", "ERROR" ,JOptionPane.ERROR_MESSAGE);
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
