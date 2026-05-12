package salabook;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;

/**
 * Dialogo modale per la selezione di un orario mediante interfaccia visuale.
 * Mostra una griglia di ore (0-23) e minuti (00, 15, 30, 45)
 * con selezione interattiva e anteprima in tempo reale.
 */
public class TimePickerDialog extends JDialog {

    private LocalTime orarioSelezionato = null;
    private int oraCorrente;
    private int minutoCorrente;

    private JLabel lblAnteprima;
    private JPanel panelOre;
    private JPanel panelMinuti;

    // Colori tema
    private static final Color BG_DARK    = new Color(30, 30, 35);
    private static final Color BG_PANEL   = new Color(40, 40, 45);
    private static final Color BG_BTN     = new Color(50, 50, 55);
    private static final Color BG_HOVER   = new Color(60, 60, 70);
    private static final Color ACCENT     = new Color(0, 150, 220);
    private static final Color ACCENT_DIM = new Color(0, 100, 160);
    private static final Color TEXT       = new Color(200, 200, 205);
    private static final Color TEXT_BRIGHT= new Color(230, 230, 235);
    private static final Color HEADER_FG  = new Color(150, 200, 255);

    public TimePickerDialog(Window parent, LocalTime orarioIniziale) {
        super((Dialog) parent, "Seleziona Orario", true);
        if (orarioIniziale == null) orarioIniziale = LocalTime.of(9, 0);
        this.oraCorrente = orarioIniziale.getHour();
        this.minutoCorrente = orarioIniziale.getMinute();
        initUI();
        pack();
        setMinimumSize(new Dimension(380, 420));
        setLocationRelativeTo(parent);
    }

    private void initUI() {
        JPanel main = new JPanel(new BorderLayout(0, 8));
        main.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        main.setBackground(BG_DARK);

        // --- Anteprima orario in alto ---
        lblAnteprima = new JLabel(formattaOrario(), JLabel.CENTER);
        lblAnteprima.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblAnteprima.setForeground(ACCENT);
        lblAnteprima.setBorder(BorderFactory.createEmptyBorder(4, 0, 8, 0));
        main.add(lblAnteprima, BorderLayout.NORTH);

        // --- Panel centrale con ore e minuti ---
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);

        // Sezione ORE
        JPanel sezOre = new JPanel(new BorderLayout(0, 4));
        sezOre.setOpaque(false);
        JLabel lblOre = new JLabel("Hour", JLabel.LEFT);
        lblOre.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblOre.setForeground(HEADER_FG);
        sezOre.add(lblOre, BorderLayout.NORTH);

        panelOre = new JPanel(new GridLayout(4, 6, 3, 3));
        panelOre.setOpaque(false);
        for (int h = 0; h < 24; h++) {
            panelOre.add(creaBottoneOra(h));
        }
        sezOre.add(panelOre, BorderLayout.CENTER);
        center.add(sezOre, BorderLayout.CENTER);

        // Sezione MINUTI
        JPanel sezMin = new JPanel(new BorderLayout(0, 4));
        sezMin.setOpaque(false);
        JLabel lblMin = new JLabel("Minutes", JLabel.LEFT);
        lblMin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMin.setForeground(HEADER_FG);
        sezMin.add(lblMin, BorderLayout.NORTH);

        panelMinuti = new JPanel(new GridLayout(1, 12, 3, 3));
        panelMinuti.setOpaque(false);
        for (int m = 0; m < 60; m += 5) {
            panelMinuti.add(creaBottoneMinuto(m));
        }
        sezMin.add(panelMinuti, BorderLayout.CENTER);
        center.add(sezMin, BorderLayout.SOUTH);

        main.add(center, BorderLayout.CENTER);

        // --- Bottoni inferiori ---
        main.add(creaBottoniInferiori(), BorderLayout.SOUTH);

        add(main);
    }

    private JButton creaBottoneOra(int ora) {
        JButton btn = new JButton(String.format("%02d", ora));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(4, 2, 4, 2));
        aggiornaStileOra(btn, ora);

        btn.addActionListener(e -> {
            oraCorrente = ora;
            aggiornaAnteprima();
            aggiornaTuttiBottoni();
        });

        return btn;
    }

    private JButton creaBottoneMinuto(int minuto) {
        JButton btn = new JButton(String.format(":%02d", minuto));
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btn.setFocusPainted(false);
        btn.setMargin(new Insets(4, 2, 4, 2));
        aggiornaStileMinuto(btn, minuto);

        btn.addActionListener(e -> {
            minutoCorrente = minuto;
            aggiornaAnteprima();
            aggiornaTuttiBottoni();
        });

        return btn;
    }

    private void aggiornaStileOra(JButton btn, int ora) {
        if (ora == oraCorrente) {
            btn.setBackground(ACCENT);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(BG_BTN);
            btn.setForeground(TEXT);
        }
        btn.setOpaque(true);
    }

    private void aggiornaStileMinuto(JButton btn, int minuto) {
        if (minuto == minutoCorrente) {
            btn.setBackground(ACCENT);
            btn.setForeground(Color.WHITE);
        } else {
            btn.setBackground(BG_BTN);
            btn.setForeground(TEXT);
        }
        btn.setOpaque(true);
    }

    private void aggiornaTuttiBottoni() {
        // Aggiorna stili bottoni ore
        Component[] compsOre = panelOre.getComponents();
        for (int i = 0; i < compsOre.length; i++) {
            if (compsOre[i] instanceof JButton) {
                aggiornaStileOra((JButton) compsOre[i], i);
            }
        }
        // Aggiorna stili bottoni minuti
        Component[] compsMin = panelMinuti.getComponents();
        for (int i = 0; i < compsMin.length; i++) {
            if (compsMin[i] instanceof JButton) {
                aggiornaStileMinuto((JButton) compsMin[i], i * 5);
            }
        }
        panelOre.repaint();
        panelMinuti.repaint();
    }

    private void aggiornaAnteprima() {
        lblAnteprima.setText(formattaOrario());
    }

    private String formattaOrario() {
        return String.format("%02d:%02d", oraCorrente, minutoCorrente);
    }

    private JPanel creaBottoniInferiori() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JButton btnAdesso = new JButton("Now");
        btnAdesso.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAdesso.setPreferredSize(new Dimension(80, 30));
        btnAdesso.setFocusPainted(false);
        btnAdesso.addActionListener(e -> {
            LocalTime adesso = LocalTime.now();
            oraCorrente = adesso.getHour();
            minutoCorrente = (adesso.getMinute() / 5) * 5; // arrotonda ai 5 min
            aggiornaAnteprima();
            aggiornaTuttiBottoni();
        });

        JButton btnConferma = new JButton("OK");
        btnConferma.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnConferma.setPreferredSize(new Dimension(80, 30));
        btnConferma.setFocusPainted(false);
        btnConferma.addActionListener(e -> {
            orarioSelezionato = LocalTime.of(oraCorrente, minutoCorrente);
            dispose();
        });

        JButton btnAnnulla = new JButton("Cancel");
        btnAnnulla.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnAnnulla.setPreferredSize(new Dimension(80, 30));
        btnAnnulla.setFocusPainted(false);
        btnAnnulla.addActionListener(e -> dispose());

        panel.add(btnAdesso);
        panel.add(btnAnnulla);
        panel.add(btnConferma);

        return panel;
    }

    /** Ritorna l'orario selezionato, oppure null se annullato */
    public LocalTime getOrarioSelezionato() {
        return orarioSelezionato;
    }
}
