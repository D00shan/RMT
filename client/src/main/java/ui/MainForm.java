package ui;

import common.dto.TrkaDTO;
import common.exceptions.ConnectionException;
import controller.Controller;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class MainForm {
    private JPanel mainPanel;
    private JButton trkeBtn;
    private JButton prijavaBtn;
    private JFrame parent;

    public MainForm() {
        initComponents();
    }

    private void initComponents() {
        trkeBtn.addActionListener(e -> prikaziTrke(false));
        prijavaBtn.addActionListener(e -> prikaziTrke(true));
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

    private void prikaziTrke(boolean prijava) {
        setButtonsEnabled(false);

        new SwingWorker<List<TrkaDTO>, Void>() {
            @Override
            protected List<TrkaDTO> doInBackground() throws ConnectionException {
                return Controller.INSTANCE.getTrke();
            }

            @Override
            protected void done() {
                try {
                    List<TrkaDTO> trke = get();
                    if (prijava)
                        new PrijavaForm(parent, trke).init();
                    else
                        new TrkeForm(parent, trke).init();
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
