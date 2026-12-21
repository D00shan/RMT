package ui;

import javax.swing.*;

public class RegistracijaForm {
    private JPanel mainPanel;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField imeField;
    private JTextField prezimeField;
    private JTextField jmbgField;
    private JTextField emailField;
    private JButton registracijaBtn;
    private JDialog parent;
    private JFrame owner;

    public RegistracijaForm(JFrame owner) {
        this.owner = owner;
    }

    public void init() {
        parent = new JDialog(owner,"Registracija", true);

        parent.setContentPane(mainPanel);
        parent.setSize(500, 500);
        parent.setLocationRelativeTo(parent.getOwner());
        parent.setVisible(true);
    }
}
