package ui.tableModels;

import common.domain.Trka;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class TrkeTableModel extends AbstractTableModel {
    private List<Trka> trke;

    public TrkeTableModel(List<Trka> trke) {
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
        Trka trka = trke.get(i);

        if(j == 0) {
            return trka.getNaziv();
        } else {
            return trka.getMaxMesta();
        }
    }

    @Override
    public String getColumnName(int column) {
        if(column == 0) {
            return "Naziv";
        } else {
            return "Kapacitet";
        }
    }
}
