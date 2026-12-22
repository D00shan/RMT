package ui.tableModels;

import common.dto.TrkaDTO;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class TrkeTableModel extends AbstractTableModel {
    private List<TrkaDTO> trke;

    public TrkeTableModel(List<TrkaDTO> trke) {
        this.trke = trke;
    }

    @Override
    public int getRowCount() {
        return trke.size();
    }

    @Override
    public int getColumnCount() {
        return 3;
    }

    @Override
    public Object getValueAt(int i, int j) {
        TrkaDTO dto = trke.get(i);
        return switch (j) {
            case 0 -> dto.trka().getNaziv();
            case 1 -> dto.brojSlobodnihMesta();
            case 2 -> dto.brojSlobodnihVipMesta();
            default -> throw new IndexOutOfBoundsException(j);
        };
    }

    @Override
    public String getColumnName(int column) {
        return switch (column) {
            case 0 -> "Naziv";
            case 1 -> "Slobodna obična mesta";
            case 2 -> "Slobodna VIP mesta";
            default -> throw new IndexOutOfBoundsException(column);
        };
    }
}
