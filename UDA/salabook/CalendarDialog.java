package salabook;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.stream.IntStream;

/**
 * Dialogo modale per la selezione di una data mediante calendario visuale.
 * Mostra un calendario mensile con navigazione ai mesi precedenti/successivi.
 */
public class CalendarDialog extends JDialog {

    private LocalDate dataSelezionata = null;
    private YearMonth meseMostrato;

    public CalendarDialog(Window parent, LocalDate dataIniziale) {
        super((Dialog) parent, "Seleziona Data", true);
        this.meseMostrato = YearMonth.from(dataIniziale);
        initUI(dataIniziale);
        pack();
        setMinimumSize(new Dimension(350, 350));
        setLocationRelativeTo(parent);
    }

    private void initUI(LocalDate dataIniziale) {
        JPanel panelPrincipale = new JPanel(new BorderLayout(5, 5));
        panelPrincipale.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        panelPrincipale.setBackground(new Color(40, 40, 45));

        // Header con navigazione mese/anno
        panelPrincipale.add(creaHeaderNavigazione(), BorderLayout.NORTH);

        // Calendario
        JPanel panelCalendario = new JPanel();
        panelCalendario.setName("panelCalendario");
        panelCalendario.setLayout(new BorderLayout());
        panelCalendario.setBackground(new Color(40, 40, 45));
        panelCalendario.add(creaCalendarPanel(dataIniziale), BorderLayout.CENTER);
        panelPrincipale.add(panelCalendario, BorderLayout.CENTER);

        // Pulsanti inferiori
        panelPrincipale.add(creaBottoniInferiori(), BorderLayout.SOUTH);

        add(panelPrincipale);
    }

    /** Crea il header con i pulsanti di navigazione e il mese/anno */
    private JPanel creaHeaderNavigazione() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(40, 40, 45));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        JButton btnPrecedente = new JButton("< Prev");
        btnPrecedente.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnPrecedente.setPreferredSize(new Dimension(80, 35));
        btnPrecedente.addActionListener(e -> cambiaMese(-1));

        JButton btnSuccessivo = new JButton("Next >");
        btnSuccessivo.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnSuccessivo.setPreferredSize(new Dimension(80, 35));
        btnSuccessivo.addActionListener(e -> cambiaMese(1));

        JLabel lblMese = new JLabel(meseMostrato.toString(), JLabel.CENTER);
        lblMese.setName("lblMese");
        lblMese.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblMese.setForeground(new Color(200, 200, 205));

        panel.add(btnPrecedente, BorderLayout.WEST);
        panel.add(lblMese, BorderLayout.CENTER);
        panel.add(btnSuccessivo, BorderLayout.EAST);

        return panel;
    }

    /** Crea il panel principale del calendario con il grid dei giorni */
    private JPanel creaCalendarPanel(LocalDate dataIniziale) {
        JPanel panel = new JPanel(new GridLayout(7, 7, 4, 4));
        panel.setBackground(new Color(40, 40, 45));

        // Intestazione con i giorni della settimana
        String[] giorniSett = {"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"};
        for (String giorno : giorniSett) {
            JLabel lblGiorno = new JLabel(giorno, JLabel.CENTER);
            lblGiorno.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lblGiorno.setForeground(new Color(150, 200, 255));
            panel.add(lblGiorno);
        }

        // Calcola il primo giorno del mese e quanti giorni ha
        LocalDate primoDelMese = meseMostrato.atDay(1);
        int giornoDellaSett = primoDelMese.getDayOfWeek().getValue(); // 1=Lunedì, 7=Domenica
        int giorniDelMese = meseMostrato.lengthOfMonth();

        // Aggiunge i giorni del mese precedente (grigiati)
        LocalDate giornoCorrente = primoDelMese.minusDays(giornoDellaSett - 1);
        for (int i = 0; i < giornoDellaSett - 1; i++) {
            JButton btnGiorno = new JButton(String.valueOf(giornoCorrente.getDayOfMonth()));
            btnGiorno.setEnabled(false);
            btnGiorno.setForeground(new Color(80, 80, 90));
            btnGiorno.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btnGiorno.setBackground(new Color(35, 35, 40));
            btnGiorno.setOpaque(true);
            panel.add(btnGiorno);
            giornoCorrente = giornoCorrente.plusDays(1);
        }

        // Aggiunge i giorni del mese corrente
        for (int i = 1; i <= giorniDelMese; i++) {
            LocalDate giorno = LocalDate.of(meseMostrato.getYear(), meseMostrato.getMonth(), i);
            JButton btnGiorno = creaBottoneGiorno(giorno, dataIniziale);
            panel.add(btnGiorno);
        }

        // Aggiunge i giorni del mese successivo (grigiati) per completare la griglia
        giornoCorrente = LocalDate.of(meseMostrato.getYear(), meseMostrato.getMonth(), giorniDelMese).plusDays(1);
        int giorniRestanti = (7 * 6) - (giornoDellaSett - 1 + giorniDelMese);
        for (int i = 0; i < giorniRestanti; i++) {
            JButton btnGiorno = new JButton(String.valueOf(giornoCorrente.getDayOfMonth()));
            btnGiorno.setEnabled(false);
            btnGiorno.setForeground(new Color(80, 80, 90));
            btnGiorno.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            btnGiorno.setBackground(new Color(35, 35, 40));
            btnGiorno.setOpaque(true);
            panel.add(btnGiorno);
            giornoCorrente = giornoCorrente.plusDays(1);
        }

        return panel;
    }

    /** Crea un bottone per un giorno del mese */
    private JButton creaBottoneGiorno(LocalDate giorno, LocalDate dataIniziale) {
        JButton btn = new JButton(String.valueOf(giorno.getDayOfMonth()));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btn.setBackground(new Color(50, 50, 55));
        btn.setForeground(new Color(200, 200, 205));
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        
        // Evidenzia il giorno selezionato inizialmente
        if (giorno.equals(dataIniziale)) {
            btn.setBackground(new Color(0, 150, 220));
            btn.setForeground(Color.WHITE);
        }

        btn.addActionListener(e -> {
            dataSelezionata = giorno;
            dispose();
        });

        return btn;
    }

    /** Cambia il mese mostrato (positivo per avanti, negativo per indietro) */
    private void cambiaMese(int mesi) {
        meseMostrato = meseMostrato.plusMonths(mesi);

        // Aggiorna il label e il calendario
        Component comp = findComponentByName(this, "lblMese");
        if (comp instanceof JLabel) {
            ((JLabel) comp).setText(meseMostrato.toString());
        }

        // Ricrea il calendario
        Component panelCalendario = findComponentByName(this, "panelCalendario");
        if (panelCalendario instanceof JPanel) {
            JPanel panel = (JPanel) panelCalendario;
            panel.removeAll();
            panel.add(creaCalendarPanel(LocalDate.now()), BorderLayout.CENTER);
            panel.revalidate();
            panel.repaint();
        }
    }

    /** Utility: trova un componente per nome */
    private Component findComponentByName(Container container, String name) {
        for (Component c : container.getComponents()) {
            if (name.equals(c.getName())) return c;
            if (c instanceof Container) {
                Component result = findComponentByName((Container) c, name);
                if (result != null) return result;
            }
        }
        return null;
    }

    /** Crea i pulsanti inferiori (Oggi, Annulla) */
    private JPanel creaBottoniInferiori() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panel.setBackground(new Color(40, 40, 45));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JButton btnOggi = new JButton("Today");
        btnOggi.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnOggi.setPreferredSize(new Dimension(90, 32));
        btnOggi.setFocusPainted(false);
        btnOggi.addActionListener(e -> {
            dataSelezionata = LocalDate.now();
            dispose();
        });

        JButton btnAnnulla = new JButton("Cancel");
        btnAnnulla.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAnnulla.setPreferredSize(new Dimension(90, 32));
        btnAnnulla.setFocusPainted(false);
        btnAnnulla.addActionListener(e -> dispose());

        panel.add(btnOggi);
        panel.add(btnAnnulla);

        return panel;
    }

    /** Ritorna la data selezionata, oppure null se annullato */
    public LocalDate getDataSelezionata() {
        return dataSelezionata;
    }
}
