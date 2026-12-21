package ui;

import common.domain.Email;
import common.domain.JMBG;
import common.dto.PrijavaDTO;
import common.exceptions.ConnectionException;
import controller.Controller;
import ui.tableModels.PrijaveTableModel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PrijaveForm {
    private JPanel panel1;
    private JTextField jmbgField;
    private JTextField emailField;
    private JButton pretragaBtn;
    private JTable table;
    private JButton closeBtn;
    private final JDialog parent;

    public PrijaveForm(JFrame owner) {
        parent = new JDialog(owner, "Pregled prijava", true);
        parent.setContentPane(panel1);
        parent.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        table.setModel(new PrijaveTableModel(List.of()));
        pretragaBtn.addActionListener(this::pretragaHandler);
        closeBtn.addActionListener(e -> parent.dispose());
    }

    private void pretragaHandler(ActionEvent event) {
        String jmbg = jmbgField.getText().trim();
        String email = emailField.getText().trim();
        table.setModel(new PrijaveTableModel(List.of()));

        try {
            new JMBG(jmbg);
            new Email(email);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(parent, "Unesite ispravan JMBG i e-mail.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        setControlsEnabled(false);
        new SwingWorker<List<PrijavaDTO>, Void>() {
            @Override
            protected List<PrijavaDTO> doInBackground() throws ConnectionException {
                return Controller.INSTANCE.getPrijave(jmbg, email);
            }

            @Override
            protected void done() {
                try {
                    List<PrijavaDTO> prijave = get();
                    table.setModel(new PrijaveTableModel(prijave));
                    if (prijave.isEmpty())
                        JOptionPane.showMessageDialog(parent, "Nema prijava za uneti JMBG i e-mail.");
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
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void setControlsEnabled(boolean enabled) {
        jmbgField.setEnabled(enabled);
        emailField.setEnabled(enabled);
        pretragaBtn.setEnabled(enabled);
        closeBtn.setEnabled(enabled);
        parent.setDefaultCloseOperation(enabled ? JDialog.DISPOSE_ON_CLOSE : JDialog.DO_NOTHING_ON_CLOSE);
    }

    public void init() {
        parent.setSize(950, 500);
        parent.setLocationRelativeTo(parent.getOwner());
        parent.setVisible(true);
    }
}
