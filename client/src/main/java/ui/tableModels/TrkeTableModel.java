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
        return 2;
    }

    @Override
    public Object getValueAt(int i, int j) {
        TrkaDTO dto = trke.get(i);

        if(j == 0) {
            return dto.trka().getNaziv();
        } else {
            return dto.brojSlobodnihMesta();
        }
    }

    @Override
    public String getColumnName(int column) {
        if(column == 0) {
            return "Naziv";
        } else {
            return "Slobodna mesta";
        }
    }
}
