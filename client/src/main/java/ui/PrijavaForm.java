package ui;

import common.domain.Email;
import common.domain.Gradjanin;
import common.domain.JMBG;
import common.domain.Korisnik;
import common.domain.Prijava;
import common.domain.RegistrovanaPrijava;
import common.domain.StartPaket;
import common.domain.Trka;
import common.domain.Velicina;
import common.dto.NovaPrijavaDTO;
import common.dto.TrkaDTO;
import common.exceptions.ConnectionException;
import controller.Controller;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PrijavaForm {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");
    private JPanel mainPanel;
    private JTextField imeField;
    private JTextField prezimeField;
    private JTextField jmbgField;
    private JTextField emailField;
    private JComboBox<String> trkaBox;
    private JComboBox<Velicina> velicinaBox;
    private JCheckBox vipBox;
    private JButton prijavaBtn;
    private final JDialog parent;
    private final List<TrkaDTO> trke = new ArrayList<>();

    public PrijavaForm(JFrame owner, List<TrkaDTO> podaci, Korisnik korisnik) {
        parent = new JDialog(owner, "Prijava na trku", true);
        if (korisnik != null) {
            Gradjanin gradjanin = korisnik.getGradjanin();
            imeField.setText(gradjanin.getIme());
            prezimeField.setText(gradjanin.getPrezime());
            jmbgField.setText(gradjanin.getJmbg().toString());
            emailField.setText(korisnik.getEmail().toString());

            imeField.setEnabled(false);
            prezimeField.setEnabled(false);
            jmbgField.setEnabled(false);
            emailField.setEnabled(false);
        }

        vipBox.setEnabled(korisnik != null);
        LocalDateTime sada = LocalDateTime.now();
        for (TrkaDTO dto : podaci) {
            Trka trka = dto.trka();
            if (trka.isPrijavaOtvorena(sada) && (dto.imaMesta(StartPaket.OBICAN)
                    || korisnik != null && dto.imaMesta(StartPaket.VIP))) {
                trke.add(dto);
                trkaBox.addItem(trka.getNaziv() + " — " + FORMAT.format(trka.getVremeOdrzavanja()));
            }
        }
        velicinaBox.setModel(new DefaultComboBoxModel<>(Velicina.values()));
        prijavaBtn.addActionListener(e -> prijaviSe());
    }

    public void init() {
        if (trke.isEmpty()) {
            JOptionPane.showMessageDialog(parent.getOwner(), "Nema dostupnih trka za prijavu.");
            parent.dispose();
            return;
        }
        parent.setContentPane(mainPanel);
        parent.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        parent.pack();
        parent.setLocationRelativeTo(parent.getOwner());
        parent.setVisible(true);
    }

    private void prijaviSe() {
        String ime = imeField.getText().strip();
        String prezime = prezimeField.getText().strip();
        Velicina velicina = (Velicina) velicinaBox.getSelectedItem();
        if (ime.isEmpty() || prezime.isEmpty() || velicina == null) {
            JOptionPane.showMessageDialog(parent, "Unesite ime i prezime i izaberite veličinu majice.",
                    "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        TrkaDTO trka = trke.get(trkaBox.getSelectedIndex());
        StartPaket paket = vipBox.isSelected() ? StartPaket.VIP : StartPaket.OBICAN;
        if (!trka.imaMesta(paket)) {
            JOptionPane.showMessageDialog(parent, "Nema slobodnih mesta za izabrani startni paket.",
                    "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        NovaPrijavaDTO prijava;
        try {
            JMBG jmbg = new JMBG(jmbgField.getText().strip());
            Email email = new Email(emailField.getText().strip());
            Gradjanin gradjanin = new Gradjanin(jmbg, ime, prezime);
            prijava = new NovaPrijavaDTO(gradjanin, email, trka.trka().getTrkaID(), velicina, paket);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(parent, "Neispravan format JMBG-a ili e-mail adrese.",
                    "Greška", JOptionPane.ERROR_MESSAGE);
            return;
        }

        prijavaBtn.setEnabled(false);
        parent.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        new SwingWorker<Prijava, Void>() {
            @Override
            protected Prijava doInBackground() throws ConnectionException {
                return Controller.INSTANCE.postPrijava(prijava);
            }

            @Override
            protected void done() {
                try {
                    ponudiPotvrdu(get());
                    parent.dispose();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    if (e.getCause() instanceof ConnectionException) {
                        JOptionPane.showMessageDialog(parent, "Prekinuta je veza sa serverom. Ishod prijave nije poznat.",
                                "Greška", JOptionPane.ERROR_MESSAGE);
                        for (Window window : Window.getWindows()) window.dispose();
                    } else {
                        String poruka = e.getCause() instanceof IllegalArgumentException
                                ? e.getCause().getMessage() : "Došlo je do greške pri prijavi.";
                        JOptionPane.showMessageDialog(parent, poruka, "Greška", JOptionPane.ERROR_MESSAGE);
                    }
                } finally {
                    prijavaBtn.setEnabled(true);
                    parent.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
                }
            }
        }.execute();
    }

    private void ponudiPotvrdu(Prijava p) {
        int izbor = JOptionPane.showConfirmDialog(parent,
                "Uspešno ste prijavljeni. Vaš startni broj je " + p.getStartniBroj()
                        + ".\nŽelite li da preuzmete potvrdu?", "Prijava", JOptionPane.YES_NO_OPTION);
        if (izbor != JOptionPane.YES_OPTION) return;

        String tekst = """
                Potvrda o prijavi na trku

                Startni broj: %d
                Ime: %s
                Prezime: %s
                JMBG: %s
                E-mail: %s
                Trka: %s
                Datum i vreme starta: %s
                Veličina majice: %s
                Datum prijave: %s
                Obaveza plaćanja startnine: %s
                """.formatted(p.getStartniBroj(), p.getGradjanin().getIme(), p.getGradjanin().getPrezime(),
                p.getGradjanin().getJmbg(), p.getEmail(), p.getTrka().getNaziv(),
                FORMAT.format(p.getTrka().getVremeOdrzavanja()), p.getVelicinaMajice(),
                FORMAT.format(p.getDatumPrijave()), p.getStartnina() ? "Da" : "Ne");
        if (p instanceof RegistrovanaPrijava r)
            tekst += "Startni paket: " + (r.getStartPaket() == StartPaket.VIP ? "VIP" : "Običan") + "\n";

        try {
            Path downloads = Path.of(System.getProperty("user.home"), "Downloads");
            Files.createDirectories(downloads);
            String naziv = "Potvrda-trka-" + p.getTrka().getTrkaID() + "-broj-" + p.getStartniBroj();
            Path fajl = downloads.resolve(naziv + ".txt");
            for (int i = 1; Files.exists(fajl); i++)
                fajl = downloads.resolve(naziv + " (" + i + ").txt");
            Files.writeString(fajl, tekst, StandardOpenOption.CREATE_NEW);
            JOptionPane.showMessageDialog(parent, "Potvrda je sačuvana u " + fajl);
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(parent, "Prijava je uspešna, ali potvrda nije sačuvana.\n" + e.getMessage(),
                    "Čuvanje potvrde", JOptionPane.WARNING_MESSAGE);
        }
    }
}
