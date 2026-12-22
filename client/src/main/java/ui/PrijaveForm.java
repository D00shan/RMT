package ui;

import common.domain.Email;
import common.domain.JMBG;
import common.domain.Korisnik;
import common.domain.Prijava;
import common.domain.Trka;
import common.domain.Velicina;
import common.dto.IzmenaPrijaveDTO;
import common.dto.TrkaDTO;
import common.exceptions.ConnectionException;
import controller.Controller;
import ui.tableModels.PrijaveTableModel;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PrijaveForm {
    private JPanel panel1;
    private JTextField jmbgField;
    private JTextField emailField;
    private JButton pretragaBtn;
    private JTable table;
    private JButton closeBtn;
    private JButton sacuvajBtn;
    private PrijaveTableModel model;
    private final JDialog parent;
    private final Korisnik korisnik;

    public PrijaveForm(JFrame owner, Korisnik korisnik) {
        this.korisnik = korisnik;
        parent = new JDialog(owner, "Pregled prijava", true);
        parent.setContentPane(panel1);
        parent.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        parent.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                zatvori();
            }
        });
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        postaviTabelu(List.of(), List.of());
        table.getSelectionModel().addListSelectionListener(e -> osveziDugme());
        pretragaBtn.addActionListener(e -> pretrazi());
        sacuvajBtn.addActionListener(e -> sacuvaj());
        closeBtn.addActionListener(e -> zatvori());
    }

    private void zatvori() {
        if (!closeBtn.isEnabled() || table.isEditing() && !table.getCellEditor().stopCellEditing()) return;
        if (model.getIzmenjeniRed() == -1 || JOptionPane.showConfirmDialog(parent,
                "Želite li da odbacite nesačuvane izmene?", "Izmena prijave",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION)
            parent.dispose();
    }

    private void osveziDugme() {
        int red = model.getIzmenjeniRed();
        sacuvajBtn.setEnabled(table.isEnabled() && red >= 0 && red == table.getSelectedRow()
                && model.isCellEditable(red, 0));
    }

    private void postaviTabelu(List<Prijava> prijave, List<TrkaDTO> trke) {
        model = new PrijaveTableModel(prijave, korisnik);
        model.addTableModelListener(e -> osveziDugme());
        table.setModel(model);
        var kolona = table.getColumnModel().getColumn(0);
        kolona.setPreferredWidth(180);
        kolona.setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            protected void setValue(Object value) {
                setText(((Trka) value).getNaziv());
            }
        });
        if (korisnik == null) return;

        table.getColumnModel().getColumn(3).setCellEditor(new DefaultCellEditor(new JComboBox<>(Velicina.values())));
        JComboBox<Trka> izbor = new JComboBox<>();
        izbor.setRenderer(new DefaultListCellRenderer() {
            private final DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                           boolean selected, boolean focus) {
                if (value instanceof Trka t)
                    value = t.getNaziv() + " — " + format.format(t.getVremeOdrzavanja());
                return super.getListCellRendererComponent(list, value, index, selected, focus);
            }
        });
        kolona.setCellEditor(new DefaultCellEditor(izbor) {
            @Override
            public Component getTableCellEditorComponent(JTable table, Object value, boolean selected, int row, int column) {
                Trka original = model.getOriginalnaTrka(row);
                DefaultComboBoxModel<Trka> dostupne = new DefaultComboBoxModel<>();
                dostupne.addElement(original);
                for (TrkaDTO dto : trke) {
                    Trka t = dto.trka();
                    if (!t.getTrkaID().equals(original.getTrkaID()) && t.isPrijavaOtvorena(LocalDateTime.now())
                            && (dto.brojSlobodnihMesta() > 0 || dto.brojSlobodnihVipMesta() > 0))
                        dostupne.addElement(t);
                }
                izbor.setModel(dostupne);
                return super.getTableCellEditorComponent(table, value, selected, row, column);
            }
        });
    }

    private void pretrazi() {
        String jmbg = jmbgField.getText().trim();
        String email = emailField.getText().trim();
        postaviTabelu(List.of(), List.of());

        try {
            new JMBG(jmbg);
            new Email(email);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(parent, "Unesite ispravan JMBG i e-mail.", "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        setControlsEnabled(false);
        new SwingWorker<List<Prijava>, Void>() {
            private List<TrkaDTO> trke = List.of();

            @Override
            protected List<Prijava> doInBackground() throws ConnectionException {
                if (korisnik != null) trke = Controller.INSTANCE.getTrke();
                return Controller.INSTANCE.getPrijave(jmbg, email);
            }

            @Override
            protected void done() {
                try {
                    List<Prijava> prijave = get();
                    postaviTabelu(prijave, trke);
                    if (prijave.isEmpty())
                        JOptionPane.showMessageDialog(parent, "Nema prijava za uneti JMBG i e-mail.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    prikaziGresku(e, "Došlo je do greške pri traženju podataka.");
                } finally {
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void sacuvaj() {
        if (table.isEditing() && !table.getCellEditor().stopCellEditing()) return;
        osveziDugme();
        if (!sacuvajBtn.isEnabled()) return;

        IzmenaPrijaveDTO izmena = model.getIzmena();
        setControlsEnabled(false);
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() throws ConnectionException {
                return Controller.INSTANCE.putPrijava(izmena);
            }

            @Override
            protected void done() {
                try {
                    JOptionPane.showMessageDialog(parent, get());
                    pretrazi();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    setControlsEnabled(true);
                } catch (ExecutionException e) {
                    prikaziGresku(e, "Došlo je do greške pri izmeni prijave.");
                    setControlsEnabled(true);
                }
            }
        }.execute();
    }

    private void prikaziGresku(ExecutionException e, String poruka) {
        if (e.getCause() instanceof ConnectionException) {
            JOptionPane.showMessageDialog(parent, "Prekinuta je veza sa serverom.", "Greška", JOptionPane.ERROR_MESSAGE);
            for (Window window : Window.getWindows()) window.dispose();
        } else {
            if (e.getCause() instanceof IllegalArgumentException) poruka = e.getCause().getMessage();
            JOptionPane.showMessageDialog(parent, poruka, "Greška", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setControlsEnabled(boolean enabled) {
        boolean pretragaEnabled = enabled && korisnik == null;
        jmbgField.setEnabled(pretragaEnabled);
        emailField.setEnabled(pretragaEnabled);
        pretragaBtn.setEnabled(pretragaEnabled);
        closeBtn.setEnabled(enabled);
        table.setEnabled(enabled);
        osveziDugme();
    }

    public void init() {
        parent.setSize(1150, 500);
        parent.setLocationRelativeTo(parent.getOwner());
        if (korisnik != null) {
            jmbgField.setText(korisnik.getGradjanin().getJmbg().toString());
            emailField.setText(korisnik.getEmail().toString());
            pretrazi();
        }
        parent.setVisible(true);
    }
}
