package salabook;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * TableModel personalizzato per visualizzare le prenotazioni in JTable.
 */
public class PrenotazioneTableModel extends AbstractTableModel {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private static final String[] COLONNE = {
        "ID", "Sala", "Capienza", "Dipendente", "Reparto", "Data", "Inizio", "Fine", "Oggetto", "Stato"
    };

    private List<Prenotazione> dati = new ArrayList<>();

    public void aggiorna(List<Prenotazione> nuoviDati) {
        this.dati = new ArrayList<>(nuoviDati);
        fireTableDataChanged();
    }

    public Prenotazione getRigaAt(int row) {
        if (row < 0 || row >= dati.size()) return null;
        return dati.get(row);
    }

    @Override public int getRowCount()    { return dati.size(); }
    @Override public int getColumnCount() { return COLONNE.length; }
    @Override public String getColumnName(int col) { return COLONNE[col]; }

    @Override
    public Object getValueAt(int row, int col) {
        Prenotazione p = dati.get(row);
        return switch (col) {
            case 0 -> p.getId();
            case 1 -> p.getNomeSala();
            case 2 -> p.getCapienza();
            case 3 -> p.getNomeDipendente();
            case 4 -> p.getReparto();
            case 5 -> p.getData().format(DATE_FMT);
            case 6 -> p.getOraInizio().format(TIME_FMT);
            case 7 -> p.getOraFine().format(TIME_FMT);
            case 8 -> p.getOggetto();
            case 9 -> p.getStato();
            default -> "";
        };
    }

    @Override
    public Class<?> getColumnClass(int col) {
        if (col == 2) return Integer.class; // Capienza come numero per ordinamento corretto
        return String.class;
    }

    @Override public boolean isCellEditable(int row, int col) { return false; }
}
