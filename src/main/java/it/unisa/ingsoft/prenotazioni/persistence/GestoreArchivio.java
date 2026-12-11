/**
 * @file GestoreArchivio.java
 * @brief Componente del livello di persistenza per la memorizzazione e il recupero dei dati del sistema.
 *
 * Questa classe implementa l'interfaccia contrattuale {@link it.unisa.ingsoft.prenotazioni.model.ArchivioDAO}.
 * È responsabile del salvataggio e caricamento dello stato dell'applicazione (elenchi di aule, docenti
 * e prenotazioni) su file binario mediante serializzazione ad oggetti Java, nonché della generazione
 * ed esportazione su file di testo (.txt) del prospetto orario settimanale delle prenotazioni per una data aula.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.persistence;

import it.unisa.ingsoft.prenotazioni.model.ArchivioDAO;
import it.unisa.ingsoft.prenotazioni.model.Aula;
import it.unisa.ingsoft.prenotazioni.model.Docente;
import it.unisa.ingsoft.prenotazioni.model.Prenotazione;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class GestoreArchivio implements ArchivioDAO {

    /**
     * @brief Nome predefinito del file binario di archivio.
     */
    private static final String FILE_ARCHIVIO_DEFAULT = "archivio_prenotazioni.dat";

    /**
     * @brief Suffisso del file temporaneo usato per garantire un salvataggio sicuro.
     */
    private static final String SUFFISSO_TEMP = ".tmp";

    /**
     * @brief Numero di giorni inclusi nel prospetto settimanale (da lunedì a domenica).
     */
    private static final int GIORNI_SETTIMANA = 7;

    private static final String[] NOMI_GIORNI = {
            "LUNEDI", "MARTEDI", "MERCOLEDI", "GIOVEDI", "VENERDI", "SABATO", "DOMENICA"
    };

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_ORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final String SEPARATORE_DOPPIO =
            "================================================================================";
    private static final String SEPARATORE_SINGOLO =
            "--------------------------------------------------------------------------------";

    /**
     * @brief File fisico su disco impiegato come archivio persistente dei dati.
     */
    private final File fileArchivio;

    /**
     * @brief Struttura interna di supporto per raggruppare i dati letti dall'archivio binario.
     */
    private static class ContenutoArchivio {
        final List<Aula> aule;
        final List<Docente> docenti;
        final List<Prenotazione> prenotazioni;

        ContenutoArchivio(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) {
            this.aule = aule;
            this.docenti = docenti;
            this.prenotazioni = prenotazioni;
        }
    }

    /**
     * @brief Costruttore di default.
     *
     * Inizializza il gestore impostando il percorso predefinito dell'archivio binario
     * al file locale "archivio_prenotazioni.dat".
     */
    public GestoreArchivio() {
        this.fileArchivio = new File(FILE_ARCHIVIO_DEFAULT);
    }

    /**
     * @brief Costruttore con istanza di File specificata.
     *
     * Permette di iniettare un file di destinazione personalizzato (utile anche in fase di test).
     *
     * @param[in] fileArchivio Oggetto {@link File} rappresentante il file fisico dell'archivio.
     */
    public GestoreArchivio(File fileArchivio) {
        this.fileArchivio = Objects.requireNonNull(fileArchivio, "Il file di archivio non può essere nullo.");
    }

    /**
     * @brief Costruttore con percorso stringa.
     *
     * @param[in] percorsoFile Stringa indicante il percorso relativo o assoluto del file di salvataggio.
     */
    public GestoreArchivio(String percorsoFile) {
        Objects.requireNonNull(percorsoFile, "Il percorso del file non può essere nullo.");
        if (percorsoFile.isBlank()) {
            throw new IllegalArgumentException("Il percorso del file non può essere vuoto.");
        }
        this.fileArchivio = new File(percorsoFile.trim());
    }

    /**
     * @brief Restituisce il file fisico associato all'archivio dei dati.
     *
     * @return L'oggetto {@link File} di riferimento per la persistenza.
     */
    public File getFileArchivio() {
        return fileArchivio;
    }

    /**
     * @brief Salva in modo atomico e persistente gli elenchi completi di aule, docenti e prenotazioni.
     *
     * @pre I parametri aule, docenti e prenotazioni non devono essere nulli (possono essere liste vuote).
     * @post Il file fisico puntato da {@link #fileArchivio} viene sovrascritto con lo stato aggiornato.
     *
     * @param[in] aule Lista di tutte le aule registrate da persistere.
     * @param[in] docenti Lista di tutti i docenti registrati da persistere.
     * @param[in] prenotazioni Lista di tutte le prenotazioni attive da persistere.
     * @throws IOException Se si verifica un errore durante l'apertura, scrittura o chiusura dello stream del file.
     */
    @Override
    public void salvaDati(List<Aula> aule, List<Docente> docenti, List<Prenotazione> prenotazioni) throws IOException {
        Objects.requireNonNull(aule, "La lista delle aule non può essere nulla.");
        Objects.requireNonNull(docenti, "La lista dei docenti non può essere nulla.");
        Objects.requireNonNull(prenotazioni, "La lista delle prenotazioni non può essere nulla.");

        assicuraCartellaEsistente(fileArchivio);

        File fileTemporaneo = new File(fileArchivio.getAbsolutePath() + SUFFISSO_TEMP);

        try (FileOutputStream fos = new FileOutputStream(fileTemporaneo);
             BufferedOutputStream bos = new BufferedOutputStream(fos);
             ObjectOutputStream oos = new ObjectOutputStream(bos)) {
            oos.writeObject(new ArrayList<>(aule));
            oos.writeObject(new ArrayList<>(docenti));
            oos.writeObject(new ArrayList<>(prenotazioni));
        } catch (IOException e) {
            fileTemporaneo.delete();
            throw e;
        }

        Files.move(fileTemporaneo.toPath(), fileArchivio.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    /**
     * @brief Recupera dal file di archivio l'elenco delle aule salvate in precedenza.
     *
     * @pre Il file di archivio deve esistere ed essere accessibile in lettura.
     * @post Viene restituita la lista deserializzata delle aule; se il file non esiste, restituisce una lista vuota.
     *
     * @return Lista di istanze di {@link Aula} deserializzate.
     * @throws IOException In caso di problemi di I/O o danneggiamento del file.
     * @throws ClassNotFoundException Se la classe serializzata non è presente nel classpath corrente.
     */
    @Override
    public List<Aula> caricaAule() throws IOException, ClassNotFoundException {
        ContenutoArchivio contenuto = leggiArchivio();
        return (contenuto == null) ? new ArrayList<>() : contenuto.aule;
    }

    /**
     * @brief Recupera dal file di archivio l'elenco dei docenti salvati in precedenza.
     *
     * @pre Il file di archivio deve esistere ed essere accessibile in lettura.
     * @post Viene restituita la lista deserializzata dei docenti; se il file non esiste, restituisce una lista vuota.
     *
     * @return Lista di istanze di {@link Docente} deserializzate.
     * @throws IOException In caso di problemi di I/O o danneggiamento del file.
     * @throws ClassNotFoundException Se la classe serializzata non è presente nel classpath corrente.
     */
    @Override
    public List<Docente> caricaDocenti() throws IOException, ClassNotFoundException {
        ContenutoArchivio contenuto = leggiArchivio();
        return (contenuto == null) ? new ArrayList<>() : contenuto.docenti;
    }

    /**
     * @brief Recupera dal file di archivio l'elenco delle prenotazioni registrate in precedenza.
     *
     * @pre Il file di archivio deve esistere ed essere accessibile in lettura.
     * @post Viene restituita la lista deserializzata delle prenotazioni; se il file non esiste, restituisce una lista vuota.
     *
     * @return Lista di istanze di {@link Prenotazione} deserializzate.
     * @throws IOException In caso di problemi di I/O o danneggiamento del file.
     * @throws ClassNotFoundException Se la classe serializzata non è presente nel classpath corrente.
     */
    @Override
    public List<Prenotazione> caricaPrenotazioni() throws IOException, ClassNotFoundException {
        ContenutoArchivio contenuto = leggiArchivio();
        return (contenuto == null) ? new ArrayList<>() : contenuto.prenotazioni;
    }

    /**
     * @brief Genera ed esporta il prospetto dell'orario settimanale delle prenotazioni per una determinata aula.
     *
     * Implementa il requisito di esportazione su file di testo (.txt) leggibile, formattando
     * giorno per giorno gli orari, le attività e i docenti incaricati.
     *
     * @pre L'aula, la data del lunedì iniziale, la lista delle prenotazioni e il file di destinazione non devono essere nulli.
     * @post Viene scritto su disco il file formattato contenente il prospetto per la settimana indicata.
     *
     * @param[in] aula L'aula oggetto dell'orario settimanale.
     * @param[in] lunediSettimana La data del lunedì che apre la settimana di riferimento.
     * @param[in] prenotazioniSettimana L'insieme delle prenotazioni programmate per quell'aula nella settimana.
     * @param[in] fileDestinazione Il file fisico (.txt) su cui salvare il documento.
     * @throws IOException Se si verifica un errore durante la creazione o la scrittura del file.
     */
    @Override
    public void esportaOrarioSettimanale(Aula aula, LocalDate lunediSettimana,
                                         List<Prenotazione> prenotazioniSettimana,
                                         File fileDestinazione) throws IOException {
        Objects.requireNonNull(aula, "L'aula non può essere nulla.");
        Objects.requireNonNull(lunediSettimana, "La data del lunedì non può essere nulla.");
        Objects.requireNonNull(prenotazioniSettimana, "La lista delle prenotazioni non può essere nulla.");
        Objects.requireNonNull(fileDestinazione, "Il file di destinazione non può essere nullo.");

        if (lunediSettimana.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("La data di inizio settimana deve essere un lunedì.");
        }

        scriviTestoOrario(fileDestinazione, aula, lunediSettimana, prenotazioniSettimana);
    }

    /**
     * @brief Legge e deserializza in un'unica operazione le tre liste salvate nell'archivio binario.
     *
     * @return Un oggetto {@link ContenutoArchivio} con i dati caricati, oppure null se il file non esiste ancora.
     * @throws IOException Se il file è illeggibile o ha un formato non valido.
     * @throws ClassNotFoundException Se una classe serializzata non viene trovata.
     */
    @SuppressWarnings("unchecked")
    private ContenutoArchivio leggiArchivio() throws IOException, ClassNotFoundException {
        if (!fileArchivio.exists()) {
            return null;
        }
        try (FileInputStream fis = new FileInputStream(fileArchivio);
             BufferedInputStream bis = new BufferedInputStream(fis);
             ObjectInputStream ois = new ObjectInputStream(bis)) {
            List<Aula> aule = (List<Aula>) ois.readObject();
            List<Docente> docenti = (List<Docente>) ois.readObject();
            List<Prenotazione> prenotazioni = (List<Prenotazione>) ois.readObject();
            return new ContenutoArchivio(aule, docenti, prenotazioni);
        } catch (ClassCastException e) {
            throw new IOException("Il formato del file di archivio è corrotto o non valido.", e);
        }
    }

    /**
     * @brief Verifica l'esistenza della directory padre del file e la crea se mancante.
     *
     * @param[in] file Il file di destinazione.
     * @throws IOException Se la creazione della directory fallisce.
     */
    private void assicuraCartellaEsistente(File file) throws IOException {
        File cartellaPadre = file.getParentFile();
        if (cartellaPadre != null && !cartellaPadre.exists() && !cartellaPadre.mkdirs()) {
            throw new IOException("Impossibile creare la cartella di destinazione: " + cartellaPadre.getPath());
        }
    }

    /**
     * @brief Metodo ausiliario interno preposto alla formattazione e scrittura testuale del prospetto orario.
     *
     * @param[in] file Il puntatore al file su disco.
     * @param[in] aula L'aula di riferimento.
     * @param[in] lunedi Il lunedì iniziale della settimana.
     * @param[in] prenotazioni L'elenco delle prenotazioni della settimana.
     * @throws IOException In caso di fallimento delle operazioni di stream I/O.
     */
    private void scriviTestoOrario(File file, Aula aula, LocalDate lunedi,
                                   List<Prenotazione> prenotazioni) throws IOException {
        assicuraCartellaEsistente(file);
        LocalDate domenica = lunedi.plusDays(GIORNI_SETTIMANA - 1L);

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, StandardCharsets.UTF_8))) {
            scriviRiga(writer, SEPARATORE_DOPPIO);
            scriviRiga(writer, "PROSPETTO ORARIO SETTIMANALE AULA");
            scriviRiga(writer, SEPARATORE_DOPPIO);
            scriviRiga(writer, "Aula:       " + aula.getNome() + " (" + aula.getCodiceIdentificativo() + ")");
            scriviRiga(writer, "Ubicazione: Edificio " + aula.getEdificio() + " - Piano " + aula.getPiano());
            scriviRiga(writer, "Capienza:   " + aula.getCapienza() + " posti");
            scriviRiga(writer, "Stato:      " + aula.getStato());
            scriviRiga(writer, "Settimana:  dal " + lunedi.format(FORMATO_DATA)
                    + " al " + domenica.format(FORMATO_DATA));
            scriviRiga(writer, SEPARATORE_DOPPIO);
            writer.newLine();

            for (int i = 0; i < GIORNI_SETTIMANA; i++) {
                LocalDate giornoCorrente = lunedi.plusDays(i);
                scriviRiga(writer, NOMI_GIORNI[i] + " " + giornoCorrente.format(FORMATO_DATA));
                scriviRiga(writer, SEPARATORE_SINGOLO);

                List<Prenotazione> impegniGiorno = new ArrayList<>();
                for (Prenotazione p : prenotazioni) {
                    if (p.getData().equals(giornoCorrente)) {
                        impegniGiorno.add(p);
                    }
                }
                impegniGiorno.sort(Comparator.comparing(Prenotazione::getOraInizio));

                if (impegniGiorno.isEmpty()) {
                    scriviRiga(writer, "  Nessuna attività programmata.");
                } else {
                    for (Prenotazione p : impegniGiorno) {
                        String riga = "  " + p.getOraInizio().format(FORMATO_ORA)
                                + " - " + p.getOraFine().format(FORMATO_ORA)
                                + " | [" + p.getTipologia() + "] " + p.getTitolo()
                                + " - Docente: " + p.getDocente().getNominativoCompleto();

                        if (p.getPartecipantiAttesi() != null) {
                            riga += " (Partecipanti: " + p.getPartecipantiAttesi() + ")";
                        }
                        if (p.isRicorrente()) {
                            riga += " [Ricorrente]";
                        }
                        scriviRiga(writer, riga);
                    }
                }
                writer.newLine();
            }

            scriviRiga(writer, SEPARATORE_DOPPIO);
        }
    }

    /**
     * @brief Scrive una singola riga di testo seguita da un ritorno a capo sul BufferedWriter.
     *
     * @param[in] writer Lo stream di scrittura bufferizzato.
     * @param[in] testo Il contenuto della riga da scrivere.
     * @throws IOException In caso di errore di scrittura.
     */
    private void scriviRiga(BufferedWriter writer, String testo) throws IOException {
        writer.write(testo);
        writer.newLine();
    }
}