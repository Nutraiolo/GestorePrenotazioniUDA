# SalaBook

Applicazione desktop Java per la gestione delle prenotazioni di sale riunioni.

## Descrizione

**SalaBook** è uno strumento semplice e intuitivo per gestire le prenotazioni di sale aziendali. Consente di:

-  Creare, modificare ed eliminare prenotazioni
-  Selezionare date tramite calendario integrato
-  Impostare orari di inizio e fine tramite time picker
-  Prevenire conflitti di orario nella stessa sala
-  Gestire reparti e dipendenti
-  Salvare automaticamente i dati su file CSV

## Requisiti

- **Java**: versione 11 o superiore
- **FlatLaf**: libreria per il tema UI moderno (già inclusa)

## Struttura del Progetto

```
salabook/
├── Main.java                    # Entry point dell'applicazione
├── MainFrame.java               # Finestra principale
├── Prenotazione.java            # Modello dati prenotazione
├── GestorePrenotazioni.java     # Logica di business e gestione dati
├── PrenotazioneDialog.java      # Dialog per inserire/modificare prenotazioni
├── PrenotazioneTableModel.java  # Modello tabella per visualizzazione
├── CalendarDialog.java          # Selettore data
└── TimePickerDialog.java        # Selettore orario
```

## Come Avviare

1. **Windows**: Doppio-clic su `avvia.bat`
2. **Linea di comando**: 
   ```bash
   javac salabook/*.java
   java salabook.Main
   ```

## Funzionalità Principali

### Gestione Prenotazioni
- **Nuova Prenotazione**: Inserisci dipendente, sala, data/orario, reparto e oggetto
- **Modifica**: Seleziona una prenotazione e clicca "Edit" per modificarla
- **Elimina**: Rimuovi prenotazioni non più necessarie
- **Ricerca**: Filtra le prenotazioni per dipendente, sala o stato

### Sale Disponibili
- Sala A (10 posti)
- Sala B (15 posti)
- Sala C (20 posti)
- Sala Conferenze (50 posti)
- Sala Formazione (30 posti)

### Reparti
IT, HR, Marketing, Vendite, Amministrazione, Produzione, Altro

## File di Dati

Le prenotazioni sono salvate in `prenotazioni.csv` nel formato:
```csv
idPrenotazione,nomeSala,capienza,nomeDipendente,reparto,data,oraInizio,oraFine,oggetto,stato
```

## Note Tecniche

-  Controllo automatico dei conflitti di orario
-  Persistenza su CSV con encoding UTF-8
-  Validazione dei campi obbligatori
-  Interfaccia moderna con tema FlatDarkLaf
-  ID prenotazioni auto-generati

## Autor

Progetto didattico UDA
