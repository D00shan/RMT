package ui;

import common.domain.Trka;
import controller.Controller;
import ui.tableModels.TrkeTableModel;

import javax.swing.*;
import java.util.List;

public class TrkeForm {

    private final List<Trka> trke;
    private JTable table;
    private JPanel panel1;
    private JButton closeBtn;
    private JDialog parent;
    private JFrame owner;

    public TrkeForm(JFrame owner, List<Trka> trke) throws Exception {
        this.owner = owner;
        this.trke = trke;
        initcomponents();
    }

    private void initcomponents() throws Exception {
        table.setModel(new TrkeTableModel(trke));
    }

    public void init() {
        parent = new JDialog(owner, "Trke", true);
        parent.setContentPane(panel1);

        parent.setSize(500, 750);
        parent.setLocationRelativeTo(owner);
        parent.setVisible(true);
    }
}
