package salabook;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Prenotazione {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private String id;
    private String nomeSala;
    private int capienza;
    private String nomeDipendente;
    private String reparto;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    private String oggetto;
    private String stato; // "Confermata" o "Annullata"

    public Prenotazione(String id, String nomeSala, int capienza, String nomeDipendente,
                        String reparto, LocalDate data, LocalTime oraInizio, LocalTime oraFine,
                        String oggetto, String stato) {
        this.id = id;
        this.nomeSala = nomeSala;
        this.capienza = capienza;
        this.nomeDipendente = nomeDipendente;
        this.reparto = reparto;
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
        this.oggetto = oggetto;
        this.stato = stato;
    }

    // --- Getters ---
    public String getId()              { return id; }
    public String getNomeSala()        { return nomeSala; }
    public int getCapienza()           { return capienza; }
    public String getNomeDipendente()  { return nomeDipendente; }
    public String getReparto()         { return reparto; }
    public LocalDate getData()         { return data; }
    public LocalTime getOraInizio()    { return oraInizio; }
    public LocalTime getOraFine()      { return oraFine; }
    public String getOggetto()         { return oggetto; }
    public String getStato()           { return stato; }

    // --- Setters ---
    public void setNomeSala(String nomeSala)              { this.nomeSala = nomeSala; }
    public void setCapienza(int capienza)                 { this.capienza = capienza; }
    public void setNomeDipendente(String nomeDipendente)  { this.nomeDipendente = nomeDipendente; }
    public void setReparto(String reparto)                { this.reparto = reparto; }
    public void setData(LocalDate data)                   { this.data = data; }
    public void setOraInizio(LocalTime oraInizio)         { this.oraInizio = oraInizio; }
    public void setOraFine(LocalTime oraFine)             { this.oraFine = oraFine; }
    public void setOggetto(String oggetto)                { this.oggetto = oggetto; }
    public void setStato(String stato)                    { this.stato = stato; }

    /**
     * Controlla se questa prenotazione si sovrappone temporalmente con un'altra
     * sulla stessa sala e stessa data.
     */
    public boolean siSovrappone(Prenotazione altra) {
        if (!this.nomeSala.equalsIgnoreCase(altra.nomeSala)) return false;
        if (!this.data.equals(altra.data)) return false;
        // Sovrapposizione: inizio1 < fine2 AND fine1 > inizio2
        return this.oraInizio.isBefore(altra.oraFine) &&
               this.oraFine.isAfter(altra.oraInizio);
    }

    /** Serializza in formato CSV a 10 colonne */
    public String toCSV() {
        return String.join(",",
                escape(id),
                escape(nomeSala),
                String.valueOf(capienza),
                escape(nomeDipendente),
                escape(reparto),
                data.format(DATE_FMT),
                oraInizio.format(TIME_FMT),
                oraFine.format(TIME_FMT),
                escape(oggetto),
                escape(stato));
    }

    /** Deserializza da riga CSV a 10 colonne */
    public static Prenotazione fromCSV(String riga) {
        String[] parti = riga.split(",", 10);
        if (parti.length < 10) throw new IllegalArgumentException("Riga CSV non valida: " + riga);
        return new Prenotazione(
                unescape(parti[0]),
                unescape(parti[1]),
                Integer.parseInt(parti[2].trim()),
                unescape(parti[3]),
                unescape(parti[4]),
                LocalDate.parse(parti[5].trim(), DATE_FMT),
                LocalTime.parse(parti[6].trim(), TIME_FMT),
                LocalTime.parse(parti[7].trim(), TIME_FMT),
                unescape(parti[8]),
                unescape(parti[9])
        );
    }

    private static String escape(String s) {
        if (s == null) return "";
        // Sostituisce virgole e newline per sicurezza CSV
        return s.replace(",", ";").replace("\n", " ");
    }

    private static String unescape(String s) {
        return s == null ? "" : s.trim();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (cap.%d) | %s (%s) | %s %s-%s | %s | %s",
                id, nomeSala, capienza, nomeDipendente, reparto,
                data.format(DATE_FMT),
                oraInizio.format(TIME_FMT), oraFine.format(TIME_FMT),
                oggetto, stato);
    }
}
