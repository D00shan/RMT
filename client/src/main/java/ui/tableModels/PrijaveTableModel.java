package ui.tableModels;

import common.domain.*;
import common.dto.IzmenaPrijaveDTO;

import javax.swing.table.AbstractTableModel;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PrijaveTableModel extends AbstractTableModel {
    private final List<Prijava> prijave;
    private final String[] columns = {"Trka", "Vreme starta", "Startni broj", "Veličina majice", "Datum prijave", "Startnina", "Status", "VIP startni paket", "Otkaži"};
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

    private final Korisnik korisnik;
    private int izmenjeniRed = -1;
    private RegistrovanaPrijava izmena;

    public PrijaveTableModel(List<Prijava> prijave, Korisnik korisnik) {
        this.prijave = prijave;
        this.korisnik = korisnik;
    }

    public int getIzmenjeniRed() {
        return izmenjeniRed;
    }

    public IzmenaPrijaveDTO getIzmena() {
        return new IzmenaPrijaveDTO(izmena.getPrijavaID(), izmena.getTrka().getTrkaID(),
                izmena.getVelicinaMajice(), izmena.getStartPaket());
    }

    public Long getPrijavaID(int red) {
        return prijave.get(red).getPrijavaID();
    }

    public Trka getOriginalnaTrka(int red) {
        return prijave.get(red).getTrka();
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return column == 7 ? Boolean.class : Object.class;
    }

    private boolean mozeDaSeMenja(int i) {
        return korisnik != null
                && prijave.get(i) instanceof RegistrovanaPrijava p
                && p.getKorisnik().getKorisnikID().equals(korisnik.getKorisnikID())
                && p.getStatus(LocalDateTime.now()) == StatusPrijave.U_OBRADI;
    }

    public boolean mozeDaSeOtkaze(int i) {
        return izmena == null && mozeDaSeMenja(i);
    }

    @Override
    public boolean isCellEditable(int i, int j) {
        if (j == 8) return mozeDaSeOtkaze(i);
        return (j == 0 || j == 3 || j == 7) && (izmena == null || i == izmenjeniRed) && mozeDaSeMenja(i);
    }

    @Override
    public void setValueAt(Object value, int i, int j) {
        if (j == 8 || value == null || !isCellEditable(i, j)) return;

        RegistrovanaPrijava p = (RegistrovanaPrijava) prijave.get(i);
        if (izmena == null) {
            izmena = new RegistrovanaPrijava(p.getPrijavaID(), p.getStartniBroj(), p.getVelicinaMajice(),
                    p.getDatumPrijave(), p.getTrka(), p.getStartPaket(), p.getKorisnik());
            izmenjeniRed = i;
        }
        switch (j) {
            case 0 -> izmena.setTrka((Trka) value);
            case 3 -> izmena.setVelicinaMajice((Velicina) value);
            case 7 -> izmena.setStartPaket((Boolean) value ? StartPaket.VIP : StartPaket.OBICAN);
        }
        if (p.getTrka().getTrkaID().equals(izmena.getTrka().getTrkaID())
                && p.getVelicinaMajice() == izmena.getVelicinaMajice() && p.getStartPaket() == izmena.getStartPaket()) {
            izmena = null;
            izmenjeniRed = -1;
        }
        fireTableRowsUpdated(0, getRowCount() - 1);
    }

    @Override
    public int getRowCount() {
        return prijave.size();
    }

    @Override
    public int getColumnCount() {
        return korisnik == null ? columns.length - 1 : columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int i, int j) {
        Prijava prijava = i == izmenjeniRed ? izmena : prijave.get(i);

        return switch (j) {
            case 0 -> prijava.getTrka();
            case 1 -> prijava.getTrka().getVremeOdrzavanja().format(format);
            case 2 -> prijava.getTrka().getTrkaID().equals(getOriginalnaTrka(i).getTrkaID())
                    ? prijava.getStartniBroj() : "—";
            case 3 -> prijava.getVelicinaMajice();
            case 4 -> prijava.getDatumPrijave().format(format);
            case 5 -> prijava.getStartnina() ? "Da" : "Ne";
            case 6 -> switch (prijava.getStatus(LocalDateTime.now())) {
                case U_OBRADI -> "U obradi";
                case ZAKLJUCANA -> "Zaključana";
                case ZAVRSENA -> "Završena";
            };
            case 7 -> prijava instanceof RegistrovanaPrijava r && r.getStartPaket() == StartPaket.VIP;
            case 8 -> null;
            default -> throw new IndexOutOfBoundsException(j);
        };
    }
}
