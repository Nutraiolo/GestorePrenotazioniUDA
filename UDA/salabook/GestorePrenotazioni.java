package salabook;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * GestorePrenotazioni
 * Contiene tutta la logica di business:
 *  - aggiunta / eliminazione prenotazioni
 *  - controllo conflitti
 *  - ricerca
 *  - lettura / scrittura CSV
 *
 * Strutture dati:
 *  - ArrayList<Prenotazione>  → lista principale
 *  - HashMap<String, ArrayList<Prenotazione>> → per sala
 */
public class GestorePrenotazioni {

    private String csvFile = "prenotazioni.csv";
    private static final String CSV_HEADER = "idPrenotazione,nomeSala,capienza,nomeDipendente,reparto,data,oraInizio,oraFine,oggetto,stato";

    // Lista principale di tutte le prenotazioni
    private final ArrayList<Prenotazione> prenotazioni = new ArrayList<>();

    // Mappa: nome sala → lista prenotazioni di quella sala
    private final HashMap<String, ArrayList<Prenotazione>> mappaPerSala = new HashMap<>();

    // Elenco sale disponibili con capienza
    private static final List<String> SALE_DISPONIBILI = Arrays.asList(
            "Sala A", "Sala B", "Sala C", "Sala Conferenze", "Sala Formazione"
    );

    // Mappa sale → capienza di default
    private static final Map<String, Integer> CAPIENZA_SALE = new HashMap<>();
    static {
        CAPIENZA_SALE.put("Sala A", 10);
        CAPIENZA_SALE.put("Sala B", 15);
        CAPIENZA_SALE.put("Sala C", 20);
        CAPIENZA_SALE.put("Sala Conferenze", 50);
        CAPIENZA_SALE.put("Sala Formazione", 30);
    }

    // Elenco reparti disponibili
    private static final List<String> REPARTI_DISPONIBILI = Arrays.asList(
            "IT", "HR", "Marketing", "Vendite", "Amministrazione", "Produzione", "Altro"
    );

    public GestorePrenotazioni() {
        caricaDaCSV();
    }

    // -------------------------------------------------------------------------
    // OPERAZIONI CRUD
    // -------------------------------------------------------------------------

    /**
     * Aggiunge una prenotazione dopo aver verificato conflitti e validità.
     * @throws IllegalArgumentException se i dati non sono validi o c'è conflitto
     */
    public void aggiungi(Prenotazione p) {
        validaPrenotazione(p);
        controllaConflitti(p, null);
        prenotazioni.add(p);
        aggiungiInMappa(p);
        salvaSuCSV();
    }

    /**
     * Elimina la prenotazione con l'id specificato.
     * @return true se trovata ed eliminata
     */
    public boolean elimina(String id) {
        Prenotazione trovata = cercaPerId(id);
        if (trovata == null) return false;
        prenotazioni.remove(trovata);
        rimuoviDaMappa(trovata);
        salvaSuCSV();
        return true;
    }

    /**
     * Aggiorna una prenotazione esistente (elimina + reinserisce con controllo conflitti).
     * @throws IllegalArgumentException se non trovata o conflitto
     */
    public void aggiorna(String id, Prenotazione nuovi) {
        Prenotazione esistente = cercaPerId(id);
        if (esistente == null)
            throw new IllegalArgumentException("Prenotazione con ID '" + id + "' non trovata.");
        validaPrenotazione(nuovi);
        controllaConflitti(nuovi, id); // esclude sé stessa dal controllo
        // Aggiorna i campi
        esistente.setNomeSala(nuovi.getNomeSala());
        esistente.setCapienza(nuovi.getCapienza());
        esistente.setNomeDipendente(nuovi.getNomeDipendente());
        esistente.setReparto(nuovi.getReparto());
        esistente.setData(nuovi.getData());
        esistente.setOraInizio(nuovi.getOraInizio());
        esistente.setOraFine(nuovi.getOraFine());
        esistente.setOggetto(nuovi.getOggetto());
        esistente.setStato(nuovi.getStato());
        // Ricostruisce la mappa
        ricostruisciMappa();
        salvaSuCSV();
    }

    // -------------------------------------------------------------------------
    // RICERCA
    // -------------------------------------------------------------------------

    public Prenotazione cercaPerId(String id) {
        return prenotazioni.stream()
                .filter(p -> p.getId().equalsIgnoreCase(id))
                .findFirst().orElse(null);
    }

    public List<Prenotazione> cercaPerSala(String sala) {
        return mappaPerSala.getOrDefault(sala, new ArrayList<>());
    }

    public List<Prenotazione> cercaPerDipendente(String dipendente) {
        return prenotazioni.stream()
                .filter(p -> p.getNomeDipendente().toLowerCase()
                              .contains(dipendente.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Prenotazione> cercaPerData(LocalDate data) {
        return prenotazioni.stream()
                .filter(p -> p.getData().equals(data))
                .collect(Collectors.toList());
    }

    /** Ricerca libera su tutti i campi testuali */
    public List<Prenotazione> cercaLibera(String testo) {
        if (testo == null || testo.isBlank()) return new ArrayList<>(prenotazioni);
        String t = testo.toLowerCase();
        return prenotazioni.stream()
                .filter(p -> p.getId().toLowerCase().contains(t)
                        || p.getNomeSala().toLowerCase().contains(t)
                        || p.getNomeDipendente().toLowerCase().contains(t)
                        || p.getReparto().toLowerCase().contains(t)
                        || p.getOggetto().toLowerCase().contains(t)
                        || p.getStato().toLowerCase().contains(t))
                .collect(Collectors.toList());
    }

    public List<Prenotazione> getTutte() {
        return Collections.unmodifiableList(prenotazioni);
    }

    // -------------------------------------------------------------------------
    // VALIDAZIONE E CONFLITTI
    // -------------------------------------------------------------------------

    private void validaPrenotazione(Prenotazione p) {
        if (p.getId() == null || p.getId().isBlank())
            throw new IllegalArgumentException("L'ID non può essere vuoto.");
        if (p.getNomeSala() == null || p.getNomeSala().isBlank())
            throw new IllegalArgumentException("Il nome della sala non può essere vuoto.");
        if (p.getCapienza() <= 0)
            throw new IllegalArgumentException("La capienza deve essere maggiore di zero.");
        if (p.getNomeDipendente() == null || p.getNomeDipendente().isBlank())
            throw new IllegalArgumentException("Il nome del dipendente non può essere vuoto.");
        if (p.getReparto() == null || p.getReparto().isBlank())
            throw new IllegalArgumentException("Il reparto non può essere vuoto.");
        if (p.getData() == null)
            throw new IllegalArgumentException("La data non è valida.");
        if (p.getOraInizio() == null || p.getOraFine() == null)
            throw new IllegalArgumentException("Gli orari non sono validi.");
        if (!p.getOraInizio().isBefore(p.getOraFine()))
            throw new IllegalArgumentException("L'ora di inizio deve essere precedente all'ora di fine.");
        if (p.getStato() == null || p.getStato().isBlank())
            throw new IllegalArgumentException("Lo stato non può essere vuoto.");
    }

    /**
     * Controlla conflitti di orario.
     * @param escludiId se non null, esclude la prenotazione con quell'id (per aggiornamenti)
     */
    private void controllaConflitti(Prenotazione nuova, String escludiId) {
        for (Prenotazione esistente : prenotazioni) {
            if (escludiId != null && esistente.getId().equalsIgnoreCase(escludiId)) continue;
            if (esistente.siSovrappone(nuova)) {
                throw new IllegalArgumentException(
                        "CONFLITTO: La sala '" + nuova.getNomeSala() + "' è già prenotata\n" +
                        "da " + esistente.getNomeDipendente() +
                        " il " + esistente.getData() +
                        " dalle " + esistente.getOraInizio() +
                        " alle " + esistente.getOraFine() +
                        " (ID: " + esistente.getId() + ")");
            }
        }
        // Controlla anche ID duplicato (solo per nuove prenotazioni)
        if (escludiId == null && cercaPerId(nuova.getId()) != null) {
            throw new IllegalArgumentException("Esiste già una prenotazione con ID '" + nuova.getId() + "'.");
        }
    }

    // -------------------------------------------------------------------------
    // CSV
    // -------------------------------------------------------------------------

    public void caricaDaCSV() {
        File file = new File(csvFile);
        if (!file.exists()) return;
        prenotazioni.clear();
        mappaPerSala.clear();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String riga;
            int nRiga = 0;
            while ((riga = br.readLine()) != null) {
                nRiga++;
                if (nRiga == 1 && riga.startsWith("id")) continue; // salta header
                riga = riga.trim();
                if (riga.isEmpty()) continue;
                try {
                    Prenotazione p = Prenotazione.fromCSV(riga);
                    prenotazioni.add(p);
                    aggiungiInMappa(p);
                } catch (Exception e) {
                    System.err.println("Riga " + nRiga + " non valida, saltata: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Errore lettura CSV: " + e.getMessage());
        }
    }

    public void salvaSuCSV() {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(csvFile), StandardCharsets.UTF_8))) {
            pw.println(CSV_HEADER);
            for (Prenotazione p : prenotazioni) {
                pw.println(p.toCSV());
            }
        } catch (IOException e) {
            System.err.println("Errore salvataggio CSV: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // GESTIONE MAPPA PER SALA
    // -------------------------------------------------------------------------

    private void aggiungiInMappa(Prenotazione p) {
        mappaPerSala.computeIfAbsent(p.getNomeSala(), k -> new ArrayList<>()).add(p);
    }

    private void rimuoviDaMappa(Prenotazione p) {
        ArrayList<Prenotazione> lista = mappaPerSala.get(p.getNomeSala());
        if (lista != null) lista.remove(p);
    }

    private void ricostruisciMappa() {
        mappaPerSala.clear();
        for (Prenotazione p : prenotazioni) aggiungiInMappa(p);
    }

    // -------------------------------------------------------------------------
    // UTILITY
    // -------------------------------------------------------------------------

    public List<String> getSaleDisponibili() {
        return Collections.unmodifiableList(SALE_DISPONIBILI);
    }

    public List<String> getRepartiDisponibili() {
        return Collections.unmodifiableList(REPARTI_DISPONIBILI);
    }

    /** Ritorna la capienza di default per una sala */
    public int getCapienzaSala(String nomeSala) {
        return CAPIENZA_SALE.getOrDefault(nomeSala, 10);
    }

    /** Genera un ID univoco automatico nel formato PRE-XXXXXX */
    public String generaId() {
        String id;
        do {
            int n = (int)(Math.random() * 900000) + 100000;
            id = "PRE-" + n;
        } while (cercaPerId(id) != null);
        return id;
    }

    public int contaPrenotazioni() {
        return prenotazioni.size();
    }

    /** Carica le prenotazioni da un file CSV specifico */
    public void caricaDaFile(String percorso) {
        this.csvFile = percorso;
        caricaDaCSV();
    }

    /** Ritorna il percorso del file CSV attualmente in uso */
    public String getPercorsoFile() {
        return csvFile;
    }
}
