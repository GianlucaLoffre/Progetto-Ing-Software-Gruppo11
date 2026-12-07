/**
 * @file Docente.java
 * @brief Entità di dominio che modella un docente universitario all'interno del sistema.
 *
 * Rappresenta un docente titolare di corsi o responsabile di eventi/esami, identificato
 * univocamente dall'indirizzo email istituzionale e caratterizzato da cognome e nome.
 * Implementa {@link java.io.Serializable} per supportare la persistenza binaria dei dati su file.
 *
 * @author Gruppo 11
 * @version 1.0
 */
package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public class Docente implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * @brief Espressione regolare per la validazione sintattica dell'indirizzo email.
     */
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    /**
     * @brief Indirizzo email istituzionale univoco e immutabile del docente.
     */
    private final String email;

    /**
     * @brief Cognome del docente.
     */
    private String cognome;

    /**
     * @brief Nome di battesimo del docente.
     */
    private String nome;

    /**
     * @brief Costruttore completo per l'inizializzazione di un'istanza di Docente.
     *
     * @pre email, cognome e nome non devono essere nulli né composti da soli spazi bianchi;
     *      il parametro email deve rispettare un formato sintattico valido.
     * @post L'oggetto Docente viene creato con l'identificativo istituzionale e l'anagrafica valorizzati.
     *
     * @param[in] email Indirizzo email istituzionale univoco (usato come chiave primaria).
     * @param[in] cognome Cognome del docente.
     * @param[in] nome Nome del docente.
     * @throws NullPointerException Se uno qualsiasi dei parametri forniti è nullo.
     * @throws IllegalArgumentException Se email, cognome o nome sono stringhe vuote o se il formato email non è valido.
     */
    public Docente(String email, String cognome, String nome) {
        Objects.requireNonNull(email, "L'indirizzo email non può essere nullo.");
        Objects.requireNonNull(cognome, "Il cognome non può essere nullo.");
        Objects.requireNonNull(nome, "Il nome non può essere nullo.");

        String emailPulita = email.trim();
        String cognomePulito = cognome.trim();
        String nomePulito = nome.trim();

        if (emailPulita.isEmpty() || !EMAIL_PATTERN.matcher(emailPulita).matches()) {
            throw new IllegalArgumentException("Formato indirizzo email non valido: " + email);
        }
        if (cognomePulito.isEmpty()) {
            throw new IllegalArgumentException("Il cognome non può essere vuoto.");
        }
        if (nomePulito.isEmpty()) {
            throw new IllegalArgumentException("Il nome non può essere vuoto.");
        }

        this.email = emailPulita;
        this.cognome = cognomePulito;
        this.nome = nomePulito;
    }

    /**
     * @brief Restituisce l'indirizzo email istituzionale del docente.
     * @return Stringa contenente l'email univoca.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Stringa contenente il cognome.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Aggiorna il cognome del docente.
     * @pre cognome non deve essere nullo né vuoto.
     * @param[in] cognome Nuovo cognome da assegnare.
     * @throws IllegalArgumentException Se il cognome è nullo o vuoto.
     */
    public void setCognome(String cognome) {
        if (cognome == null || cognome.isBlank()) {
            throw new IllegalArgumentException("Il cognome non può essere nullo o vuoto.");
        }
        this.cognome = cognome.trim();
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Stringa contenente il nome.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Aggiorna il nome del docente.
     * @pre nome non deve essere nullo né vuoto.
     * @param[in] nome Nuovo nome da assegnare.
     * @throws IllegalArgumentException Se il nome è nullo o vuoto.
     */
    public void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Il nome non può essere nullo o vuoto.");
        }
        this.nome = nome.trim();
    }

    /**
     * @brief Restituisce il nominativo completo del docente formattato per la visualizzazione a video e nei prospetti.
     *
     * Combina cognome e nome nel formato convenzionale (es. "Rossi Mario").
     *
     * @post Restituisce una stringa non nulla contenente "Cognome Nome".
     *
     * @return Stringa rappresentante il nominativo formattato.
     */
    public String getNominativoCompleto() {
        return cognome + " " + nome;
    }

    /**
     * @brief Verifica l'uguaglianza logica tra due docenti.
     *
     * Due istanze di Docente sono considerate equivalenti se possiedono il medesimo
     * indirizzo email istituzionale (case-insensitive).
     *
     * @param[in] o Oggetto da confrontare con l'istanza corrente.
     * @return true se i due oggetti rappresentano lo stesso docente, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Docente altro = (Docente) o;
        return email.equalsIgnoreCase(altro.email);
    }

    /**
     * @brief Calcola il valore di hash dell'oggetto basato sull'indirizzo email univoco.
     *
     * @return Intero rappresentante l'hash code del docente.
     */
    @Override
    public int hashCode() {
        return Objects.hash(email.toLowerCase(Locale.ROOT));
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     *
     * Utile per la visualizzazione all'interno di componenti grafici di selezione (es. ComboBox).
     *
     * @return Stringa contenente il nominativo completo ed eventualmente l'email.
     */
    @Override
    public String toString() {
        return getNominativoCompleto() + " (" + email + ")";
    }
}