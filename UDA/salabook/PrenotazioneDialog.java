package salabook;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import com.formdev.flatlaf.FlatClientProperties;

/**
 * Dialogo modale per inserire o modificare una prenotazione.
 * Ritorna la Prenotazione compilata oppure null se l'utente annulla.
 */
public class PrenotazioneDialog extends JDialog {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private JTextField txtId, txtDipendente, txtData, txtInizio, txtFine, txtOggetto;
    private JComboBox<String> cmbSala, cmbReparto, cmbStato;
    private JSpinner spnCapienza;

    private Prenotazione risultato = null;
    private final GestorePrenotazioni gestore;
    private final boolean modalitaModifica;

    /** Costruttore per NUOVA prenotazione */
    public PrenotazioneDialog(Frame parent, GestorePrenotazioni gestore) {
        this(parent, gestore, null);
    }

    /** Costruttore per MODIFICA prenotazione esistente */
    public PrenotazioneDialog(Frame parent, GestorePrenotazioni gestore, Prenotazione daModificare) {
        super(parent, daModificare == null ? "Nuova Prenotazione" : "Modifica Prenotazione", true);
        this.gestore = gestore;
        this.modalitaModifica = (daModificare != null);
        initUI(daModificare);
        pack();
        setMinimumSize(new Dimension(460, 420));
        setLocationRelativeTo(parent);
    }

    private void initUI(Prenotazione p) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // --- Campi ---
        List<String> sale = gestore.getSaleDisponibili();
        cmbSala = new JComboBox<>(sale.toArray(new String[0]));
        cmbSala.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        // Quando si cambia sala, aggiorna la capienza di default
        cmbSala.addActionListener(e -> {
            if (!modalitaModifica || p == null) {
                String salaSel = (String) cmbSala.getSelectedItem();
                if (salaSel != null) {
                    spnCapienza.setValue(gestore.getCapienzaSala(salaSel));
                }
            }
        });

        spnCapienza = new JSpinner(new SpinnerNumberModel(10, 1, 500, 1));
        spnCapienza.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        List<String> reparti = gestore.getRepartiDisponibili();
        cmbReparto = new JComboBox<>(reparti.toArray(new String[0]));
        cmbReparto.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        cmbStato = new JComboBox<>(new String[]{"Confermata", "Annullata"});
        cmbStato.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        txtId          = new JTextField(15);
        txtDipendente  = new JTextField(15);
        txtData        = new JTextField("dd/MM/yyyy", 15);
        txtInizio      = new JTextField("HH:mm", 10);
        txtFine        = new JTextField("HH:mm", 10);
        txtOggetto     = new JTextField(20);

        txtId.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDipendente.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtData.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtInizio.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtFine.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtOggetto.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Crea il panel con il campo data e il bottone calendario
        JPanel panelData = new JPanel(new BorderLayout(4, 0));
        JButton btnCalendar = new JButton("\ud83d\udcc5");
        btnCalendar.setToolTipText("Seleziona data da calendario");
        btnCalendar.setPreferredSize(new Dimension(35, 28));
        btnCalendar.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnCalendar.addActionListener(e -> apriCalendario());
        panelData.add(txtData, BorderLayout.CENTER);
        panelData.add(btnCalendar, BorderLayout.EAST);

        // Crea il panel con il campo ora inizio e il bottone orologio
        JPanel panelInizio = new JPanel(new BorderLayout(4, 0));
        JButton btnClockInizio = new JButton("\ud83d\udd50");
        btnClockInizio.setToolTipText("Seleziona ora di inizio");
        btnClockInizio.setPreferredSize(new Dimension(35, 28));
        btnClockInizio.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnClockInizio.addActionListener(e -> apriTimePicker(txtInizio));
        panelInizio.add(txtInizio, BorderLayout.CENTER);
        panelInizio.add(btnClockInizio, BorderLayout.EAST);

        // Crea il panel con il campo ora fine e il bottone orologio
        JPanel panelFine = new JPanel(new BorderLayout(4, 0));
        JButton btnClockFine = new JButton("\ud83d\udd50");
        btnClockFine.setToolTipText("Seleziona ora di fine");
        btnClockFine.setPreferredSize(new Dimension(35, 28));
        btnClockFine.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btnClockFine.addActionListener(e -> apriTimePicker(txtFine));
        panelFine.add(txtFine, BorderLayout.CENTER);
        panelFine.add(btnClockFine, BorderLayout.EAST);

        // Pre-popola se modifica
        if (p != null) {
            txtId.setText(p.getId());
            txtId.setEditable(false);
            cmbSala.setSelectedItem(p.getNomeSala());
            spnCapienza.setValue(p.getCapienza());
            txtDipendente.setText(p.getNomeDipendente());
            cmbReparto.setSelectedItem(p.getReparto());
            txtData.setText(p.getData().format(DATE_FMT));
            txtInizio.setText(p.getOraInizio().format(TIME_FMT));
            txtFine.setText(p.getOraFine().format(TIME_FMT));
            txtOggetto.setText(p.getOggetto());
            cmbStato.setSelectedItem(p.getStato());
        } else {
            txtId.setText(gestore.generaId());
            txtId.setEditable(false);
            // Imposta capienza di default per la sala selezionata
            String salaSel = (String) cmbSala.getSelectedItem();
            if (salaSel != null) {
                spnCapienza.setValue(gestore.getCapienzaSala(salaSel));
            }
        }

        // Layout – 10 righe di campi
        int row = 0;
        addLabelField(panel, gbc, row++, "ID:",           txtId);
        addLabelField(panel, gbc, row++, "Sala:",          cmbSala);
        addLabelField(panel, gbc, row++, "Capienza:",      spnCapienza);
        addLabelField(panel, gbc, row++, "Dipendente:",    txtDipendente);
        addLabelField(panel, gbc, row++, "Reparto:",       cmbReparto);
        addLabelField(panel, gbc, row++, "Data:",          panelData);
        addLabelField(panel, gbc, row++, "Ora inizio:",    panelInizio);
        addLabelField(panel, gbc, row++, "Ora fine:",      panelFine);
        addLabelField(panel, gbc, row++, "Oggetto:",       txtOggetto);
        addLabelField(panel, gbc, row++, "Stato:",         cmbStato);

        // Bottoni
        JButton btnConferma = new JButton(modalitaModifica ? "Save" : "Add");
        JButton btnAnnulla  = new JButton("Cancel");
        btnConferma.addActionListener(e -> onConferma());
        btnAnnulla.addActionListener(e -> dispose());

        btnConferma.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnAnnulla.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnConferma.setPreferredSize(new Dimension(100, 35));
        btnAnnulla.setPreferredSize(new Dimension(100, 35));
        btnConferma.setFocusPainted(false);
        btnAnnulla.setFocusPainted(false);

        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panelBtn.setOpaque(false);
        panelBtn.add(btnAnnulla);
        panelBtn.add(btnConferma);

        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        panel.add(panelBtn, gbc);

        add(panel);
    }

    private void addLabelField(JPanel panel, GridBagConstraints gbc, int row,
                                String label, JComponent field) {
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lbl, gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void onConferma() {
        try {
            String id         = txtId.getText().trim();
            String sala       = (String) cmbSala.getSelectedItem();
            int capienza      = (Integer) spnCapienza.getValue();
            String dipend     = txtDipendente.getText().trim();
            String reparto    = (String) cmbReparto.getSelectedItem();
            String dataStr    = txtData.getText().trim();
            String inizioStr  = txtInizio.getText().trim();
            String fineStr    = txtFine.getText().trim();
            String oggetto    = txtOggetto.getText().trim();
            String stato      = (String) cmbStato.getSelectedItem();

            if (dipend.isEmpty())
                throw new IllegalArgumentException("Il campo 'Dipendente' è obbligatorio.");
            if (dataStr.isEmpty() || dataStr.equals("dd/MM/yyyy"))
                throw new IllegalArgumentException("Inserire la data nel formato dd/MM/yyyy.");
            if (inizioStr.isEmpty() || inizioStr.equals("HH:mm"))
                throw new IllegalArgumentException("Inserire l'ora di inizio nel formato HH:mm.");
            if (fineStr.isEmpty() || fineStr.equals("HH:mm"))
                throw new IllegalArgumentException("Inserire l'ora di fine nel formato HH:mm.");
            if (oggetto.isEmpty())
                throw new IllegalArgumentException("Il campo 'Oggetto' è obbligatorio.");

            LocalDate data;
            LocalTime inizio, fine;
            try { data   = LocalDate.parse(dataStr, DATE_FMT); }
            catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Data non valida. Formato richiesto: dd/MM/yyyy");
            }
            try { inizio = LocalTime.parse(inizioStr, TIME_FMT); }
            catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Ora di inizio non valida. Formato richiesto: HH:mm");
            }
            try { fine = LocalTime.parse(fineStr, TIME_FMT); }
            catch (DateTimeParseException ex) {
                throw new IllegalArgumentException("Ora di fine non valida. Formato richiesto: HH:mm");
            }

            risultato = new Prenotazione(id, sala, capienza, dipend, reparto,
                                          data, inizio, fine, oggetto, stato);
            dispose();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Errore di validazione",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Apre un calendario modale per la selezione della data */
    private void apriCalendario() {
        // Estrae la data corrente dal campo se valida
        LocalDate dataIniziale = LocalDate.now();
        try {
            String dataStr = txtData.getText().trim();
            if (!dataStr.isEmpty() && !dataStr.equals("dd/MM/yyyy")) {
                dataIniziale = LocalDate.parse(dataStr, DATE_FMT);
            }
        } catch (DateTimeParseException ignored) {
            // Usa la data di oggi se la conversione fallisce
        }

        // Crea e mostra il calendario
        CalendarDialog calendarioDialog = new CalendarDialog(this, dataIniziale);
        calendarioDialog.setVisible(true);
        LocalDate dataSel = calendarioDialog.getDataSelezionata();
        if (dataSel != null) {
            txtData.setText(dataSel.format(DATE_FMT));
        }
    }

    /** Apre un time picker modale per la selezione dell'orario */
    private void apriTimePicker(JTextField targetField) {
        LocalTime orarioIniziale = LocalTime.of(9, 0);
        try {
            String oraStr = targetField.getText().trim();
            if (!oraStr.isEmpty() && !oraStr.equals("HH:mm")) {
                orarioIniziale = LocalTime.parse(oraStr, TIME_FMT);
            }
        } catch (DateTimeParseException ignored) {
            // Usa 09:00 come default
        }

        TimePickerDialog timeDialog = new TimePickerDialog(this, orarioIniziale);
        timeDialog.setVisible(true);
        LocalTime orarioSel = timeDialog.getOrarioSelezionato();
        if (orarioSel != null) {
            targetField.setText(orarioSel.format(TIME_FMT));
        }
    }

    /** Ritorna la prenotazione compilata, oppure null se annullato */
    public Prenotazione getRisultato() {
        return risultato;
    }
}
