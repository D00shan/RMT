package ui;

import common.domain.Korisnik;
import common.dto.TrkaDTO;
import common.exceptions.ConnectionException;
import controller.Controller;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class MainForm {
    private JPanel mainPanel;
    private JButton trkeBtn;
    private JButton prijavaBtn;
    private JButton prijaveBtn;
    private JButton registracijaBtn;
    private JButton loginBtn;
    private JLabel usernameLabel;
    private JFrame parent;
    private Korisnik korisnik;

    public MainForm() {
        initComponents();
    }

    private void initComponents() {
        trkeBtn.addActionListener(e -> ucitajTrke(trke -> new TrkeForm(parent, trke).init()));
        prijavaBtn.addActionListener(e -> ucitajTrke(trke -> new PrijavaForm(parent, trke, korisnik).init()));
        prijaveBtn.addActionListener(e -> new PrijaveForm(parent, korisnik).init());
        registracijaBtn.addActionListener(e -> new RegistracijaForm(parent).init());
        loginBtn.addActionListener(e -> new LoginForm(parent, this::prikaziKorisnika).init());
    }

    private void prikaziKorisnika(Korisnik korisnik) {
        this.korisnik = korisnik;
        loginBtn.setVisible(false);
        registracijaBtn.setVisible(false);
        usernameLabel.setText("Prijavljeni korisnik: " + korisnik.getUsername());
        usernameLabel.setVisible(true);
        parent.pack();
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

    private void ucitajTrke(Consumer<List<TrkaDTO>> onSuccess) {
        setButtonsEnabled(false);

        new SwingWorker<List<TrkaDTO>, Void>() {
            @Override
            protected List<TrkaDTO> doInBackground() throws ConnectionException {
                return Controller.INSTANCE.getTrke();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    if (e.getCause() instanceof ConnectionException) {
                        JOptionPane.showMessageDialog(parent, "Prekinuta je veza sa serverom", "ERROR", JOptionPane.ERROR_MESSAGE);
                        for (Window window : Window.getWindows()) {
                            window.dispose();
                        }
                    } else {
                        JOptionPane.showMessageDialog(parent, "Došlo je do greške pri traženju podataka", "ERROR", JOptionPane.ERROR_MESSAGE);
                    }
                } finally {
                    setButtonsEnabled(true);
                }
            }
        }.execute();
    }

    private void setButtonsEnabled(boolean enabled) {
        trkeBtn.setEnabled(enabled);
        prijavaBtn.setEnabled(enabled);
        prijaveBtn.setEnabled(enabled);
        registracijaBtn.setEnabled(enabled);
        loginBtn.setEnabled(enabled);
    }

    public void init() {
        var frame = new JFrame("Main Form");

        parent = frame;

        frame.setContentPane(mainPanel);

        frame.setVisible(true);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        frame.pack();

        healthCheckHandler();
    }
}
