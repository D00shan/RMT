package ui.tableModels;

import common.dto.PrijavaDTO;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PrijaveTableModel extends AbstractTableModel {
    private final List<PrijavaDTO> prijave;
    private final String[] columns = {"Trka", "Vreme starta", "Startni broj", "Veličina majice", "Datum prijave", "Startnina", "Status"};
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy. HH:mm");

    public PrijaveTableModel(List<PrijavaDTO> prijave) {
        this.prijave = prijave;
    }

    @Override
    public int getRowCount() {
        return prijave.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int i, int j) {
        PrijavaDTO dto = prijave.get(i);
        var prijava = dto.prijava();

        return switch (j) {
            case 0 -> prijava.getTrka().getNaziv();
            case 1 -> prijava.getTrka().getVremeOdrzavanja().format(format);
            case 2 -> prijava.getStartniBroj();
            case 3 -> prijava.getVelicinaMajice();
            case 4 -> prijava.getDatumPrijave().format(format);
            case 5 -> prijava.getStartnina() ? "Da" : "Ne";
            case 6 -> switch (dto.status()) {
                case U_OBRADI -> "U obradi";
                case ZAKLJUCANA -> "Zaključana";
                case ZAVRSENA -> "Završena";
            };
            default -> throw new IndexOutOfBoundsException(j);
        };
    }
}
