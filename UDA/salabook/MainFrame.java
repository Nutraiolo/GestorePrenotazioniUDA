package salabook;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import com.formdev.flatlaf.FlatClientProperties;

/**
 * MainFrame – finestra principale dell'applicazione SalaBook.
 * Gestisce tutta la GUI Swing e coordina le operazioni sul GestorePrenotazioni.
 */
public class MainFrame extends JFrame {

    private final GestorePrenotazioni gestore = new GestorePrenotazioni();
    private final PrenotazioneTableModel tableModel = new PrenotazioneTableModel();
    private Timer autoRefreshTimer;

    private JTable tabella;
    private TableRowSorter<PrenotazioneTableModel> sorter;
    private JTextField txtCerca;
    private JLabel lblStato;

    public MainFrame() {
        super("Gestione Prenotazioni - Sale & Riunioni");
        initUI();
        aggiornaTabella(gestore.getTutte());
        aggiornaStato();
        avviaAutoRefresh();
    }

    // -------------------------------------------------------------------------
    // COSTRUZIONE UI
    // -------------------------------------------------------------------------

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(5, 5));
        add(creaToolbar(), BorderLayout.NORTH);
        add(creaAreaTabella(), BorderLayout.CENTER);
        add(creaStatusBar(), BorderLayout.SOUTH);
    }

    /** Toolbar con bottoni principali e barra di ricerca */
    private JPanel creaToolbar() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        panel.setBackground(new Color(40, 40, 45));

        // Bottoni azioni
        JPanel panelBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelBtns.setOpaque(false);

        JButton btnAggiungi  = creaBottone("New", "Aggiungi una nuova prenotazione");
        JButton btnModifica  = creaBottone("Edit", "Modifica la prenotazione selezionata");
        JButton btnElimina   = creaBottone("Delete", "Elimina la prenotazione selezionata");
        JButton btnApri      = creaBottone("Open", "Apri un file CSV diverso");

        btnAggiungi.addActionListener(e -> azioni_aggiungi());
        btnModifica.addActionListener(e -> azioni_modifica());
        btnElimina.addActionListener(e  -> azioni_elimina());
        btnApri.addActionListener(e     -> azioni_apriFile());

        panelBtns.add(btnAggiungi);
        panelBtns.add(btnModifica);
        panelBtns.add(btnElimina);
        panelBtns.add(btnApri);

        // Ricerca
        JPanel panelRicerca = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelRicerca.setOpaque(false);
        JLabel lblCerca = new JLabel("Search:");
        lblCerca.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblCerca.setForeground(new Color(200, 200, 205));
        panelRicerca.add(lblCerca);
        txtCerca = new JTextField(18);
        txtCerca.setToolTipText("Ricerca libera su tutti i campi");
        txtCerca.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Type to search...");
        txtCerca.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtCerca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { filtraTabella(); }
            public void removeUpdate(DocumentEvent e)  { filtraTabella(); }
            public void changedUpdate(DocumentEvent e) { filtraTabella(); }
        });

        panelRicerca.add(txtCerca);

        panel.add(panelBtns, BorderLayout.WEST);
        panel.add(panelRicerca, BorderLayout.EAST);
        return panel;
    }

    /** Area centrale con la JTable */
    private JScrollPane creaAreaTabella() {
        tabella = new JTable(tableModel);
        sorter  = new TableRowSorter<>(tableModel);
        tabella.setRowSorter(sorter);
        tabella.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabella.setRowHeight(30);
        tabella.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        tabella.getTableHeader().setReorderingAllowed(false);
        tabella.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tabella.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabella.setShowGrid(true);
        tabella.setGridColor(new Color(55, 55, 65));
        tabella.setBackground(new Color(40, 40, 45));
        tabella.setForeground(new Color(230, 230, 235));
        tabella.setSelectionBackground(new Color(0, 150, 220));
        tabella.setSelectionForeground(Color.WHITE);
        tabella.getTableHeader().setBackground(new Color(45, 45, 50));
        tabella.getTableHeader().setForeground(new Color(150, 200, 255));

        // Larghezze colonne
        int[] larghezze = {90, 100, 60, 110, 90, 90, 55, 55, 160, 85};
        for (int i = 0; i < larghezze.length; i++) {
            tabella.getColumnModel().getColumn(i).setPreferredWidth(larghezze[i]);
        }

        // Doppio click → modifica
        tabella.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) azioni_modifica();
            }
        });

        JScrollPane scroll = new JScrollPane(tabella);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(55, 55, 65), 1));
        scroll.getViewport().setBackground(new Color(40, 40, 45));
        return scroll;
    }

    /** Barra di stato in basso */
    private JPanel creaStatusBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(55, 55, 65)));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        panel.setBackground(new Color(40, 40, 45));
        
        lblStato = new JLabel("Ready");
        lblStato.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStato.setForeground(new Color(200, 200, 205));
        panel.add(lblStato, BorderLayout.WEST);

        JLabel lblInfo = new JLabel("Double-click to edit  |  Auto-sync: 5s");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblInfo.setForeground(new Color(120, 120, 130));
        panel.add(lblInfo, BorderLayout.EAST);
        return panel;
    }

    private JButton creaBottone(String testo, String tooltip) {
        JButton b = new JButton(testo);
        b.setToolTipText(tooltip);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setPreferredSize(new Dimension(80, 26));
        b.setFocusPainted(false);
        b.putClientProperty(FlatClientProperties.STYLE, 
            "arc: 6;" +
            "borderWidth: 1;" +
            "focusWidth: 2;");
        return b;
    }

    // -------------------------------------------------------------------------
    // AZIONI
    // -------------------------------------------------------------------------

    private void azioni_aggiungi() {
        PrenotazioneDialog dlg = new PrenotazioneDialog(this, gestore);
        dlg.setVisible(true);
        Prenotazione nuova = dlg.getRisultato();
        if (nuova == null) return;
        try {
            gestore.aggiungi(nuova);
            aggiornaTabella(gestore.getTutte());
            aggiornaStato("Prenotazione aggiunta: " + nuova.getId());
            selezionaRiga(nuova.getId());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Errore – Impossibile aggiungere", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void azioni_modifica() {
        Prenotazione selezionata = getPrenotazioneSelezionata();
        if (selezionata == null) {
            JOptionPane.showMessageDialog(this, "Seleziona una prenotazione dalla tabella.",
                    "Nessuna selezione", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        PrenotazioneDialog dlg = new PrenotazioneDialog(this, gestore, selezionata);
        dlg.setVisible(true);
        Prenotazione modificata = dlg.getRisultato();
        if (modificata == null) return;
        try {
            gestore.aggiorna(selezionata.getId(), modificata);
            aggiornaTabella(gestore.getTutte());
            aggiornaStato("Prenotazione aggiornata: " + selezionata.getId());
            selezionaRiga(selezionata.getId());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Errore – Impossibile modificare", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void azioni_elimina() {
        Prenotazione selezionata = getPrenotazioneSelezionata();
        if (selezionata == null) {
            JOptionPane.showMessageDialog(this, "Seleziona una prenotazione dalla tabella.",
                    "Nessuna selezione", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int conferma = JOptionPane.showConfirmDialog(this,
                "Eliminare la prenotazione '" + selezionata.getId() + "'?\n" +
                selezionata.getNomeSala() + " – " + selezionata.getNomeDipendente(),
                "Conferma eliminazione", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (conferma != JOptionPane.YES_OPTION) return;

        if (gestore.elimina(selezionata.getId())) {
            aggiornaTabella(gestore.getTutte());
            aggiornaStato("Prenotazione eliminata: " + selezionata.getId());
        } else {
            JOptionPane.showMessageDialog(this, "Prenotazione non trovata.",
                    "Errore", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void azioni_apriFile() {
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("Apri file CSV prenotazioni");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "File CSV (*.csv)", "csv"));
        chooser.setAcceptAllFileFilterUsed(false);

        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try {
                gestore.caricaDaFile(file.getAbsolutePath());
                aggiornaTabella(gestore.getTutte());
                setTitle("SalaBook – " + file.getName());
                aggiornaStato("File caricato: " + file.getName());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Errore durante il caricamento del file:\n" + ex.getMessage(),
                        "Errore apertura file", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Avvia il timer per auto-refresh automatico ogni 5 secondi
     */
    private void avviaAutoRefresh() {
        autoRefreshTimer = new Timer();
        autoRefreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    gestore.caricaDaCSV();
                    String testo = txtCerca.getText().trim();
                    if (testo.isEmpty()) {
                        aggiornaTabella(gestore.getTutte());
                    } else {
                        aggiornaTabella(gestore.cercaLibera(testo));
                    }
                });
            }
        }, 0, 5000); // Aggiorna ogni 5 secondi
        
        // Ferma il timer quando la finestra si chiude
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (autoRefreshTimer != null) {
                    autoRefreshTimer.cancel();
                }
                System.exit(0);
            }
        });
    }

    // -------------------------------------------------------------------------
    // RICERCA / FILTRO
    // -------------------------------------------------------------------------

    private void filtraTabella() {
        String testo = txtCerca.getText().trim();
        List<Prenotazione> risultati = gestore.cercaLibera(testo);
        aggiornaTabella(risultati);
        aggiornaStato(risultati.size() + " prenotazione/i trovata/e per «" + testo + "»");
    }

    // -------------------------------------------------------------------------
    // UTILITY GUI
    // -------------------------------------------------------------------------

    private void aggiornaTabella(List<Prenotazione> lista) {
        tableModel.aggiorna(lista);
        aggiornaStato();
    }

    private void aggiornaStato() {
        lblStato.setText("Totale prenotazioni: " + gestore.contaPrenotazioni());
    }

    private void aggiornaStato(String messaggio) {
        lblStato.setText(messaggio + "  |  Totale: " + gestore.contaPrenotazioni());
    }

    private Prenotazione getPrenotazioneSelezionata() {
        int rigaView = tabella.getSelectedRow();
        if (rigaView < 0) return null;
        int rigaModel = tabella.convertRowIndexToModel(rigaView);
        return tableModel.getRigaAt(rigaModel);
    }

    private void selezionaRiga(String id) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (id.equals(tableModel.getValueAt(i, 0))) {
                int viewRow = tabella.convertRowIndexToView(i);
                tabella.setRowSelectionInterval(viewRow, viewRow);
                tabella.scrollRectToVisible(tabella.getCellRect(viewRow, 0, true));
                break;
            }
        }
    }
}
