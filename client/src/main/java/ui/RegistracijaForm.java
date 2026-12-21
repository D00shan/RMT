package ui;

import common.domain.Email;
import common.domain.Gradjanin;
import common.domain.JMBG;
import common.domain.Korisnik;
import common.exceptions.ConnectionException;
import controller.Controller;

import javax.swing.*;
import java.awt.Window;
import java.util.concurrent.ExecutionException;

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
        registracijaBtn.addActionListener(e -> registrujSe());
    }

    public void init() {
        parent = new JDialog(owner,"Registracija", true);

        parent.setContentPane(mainPanel);
        parent.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        parent.setSize(500, 500);
        parent.setLocationRelativeTo(parent.getOwner());
        parent.setVisible(true);
    }

    private void registrujSe() {
        String username = usernameField.getText().strip();
        String password = new String(passwordField.getPassword());
        String ime = imeField.getText().strip();
        String prezime = prezimeField.getText().strip();
        String broj = jmbgField.getText().strip();
        String adresa = emailField.getText().strip();
        if (username.isEmpty() || password.isBlank() || ime.isEmpty() || prezime.isEmpty()
                || broj.isEmpty() || adresa.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Popunite sva polja.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Korisnik korisnik;
        try {
            Gradjanin gradjanin = new Gradjanin(new JMBG(broj), ime, prezime);
            korisnik = new Korisnik(null, username, password, new Email(adresa), gradjanin);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(parent, "Neispravan format JMBG-a ili e-mail adrese.",
                    "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        registracijaBtn.setEnabled(false);
        parent.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws ConnectionException {
                return Controller.INSTANCE.register(korisnik);
            }

            @Override
            protected void done() {
                try {
                    JOptionPane.showMessageDialog(parent, get(), "Registracija", JOptionPane.INFORMATION_MESSAGE);
                    parent.dispose();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    if (e.getCause() instanceof ConnectionException) {
                        JOptionPane.showMessageDialog(parent, "Prekinuta je veza sa serverom. Ishod registracije nije poznat.",
                                "Greška", JOptionPane.ERROR_MESSAGE);
                        for (Window window : Window.getWindows()) window.dispose();
                    } else {
                        String poruka = e.getCause() instanceof IllegalArgumentException
                                ? e.getCause().getMessage() : "Došlo je do greške pri registraciji.";
                        JOptionPane.showMessageDialog(parent, poruka, "Greška", JOptionPane.ERROR_MESSAGE);
                    }
                } finally {
                    registracijaBtn.setEnabled(true);
                    parent.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
                }
            }
        }.execute();
    }
}
