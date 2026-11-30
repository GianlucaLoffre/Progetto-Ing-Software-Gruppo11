package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;

/**
 * @brief Rappresenta un docente universitario gestito dal sistema di prenotazioni.
 */
public class Docente implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String email;
    private String cognome;
    private String nome;

    /**
     * @brief Costruisce una nuova istanza di Docente con i dati anagrafici e l'email specificati.
     * @param email Indirizzo email istituzionale che identifica univocamente il docente.
     * @param cognome Cognome del docente.
     * @param nome Nome del docente.
     */
    public Docente(String email, String cognome, String nome) {
        this.email = email;
        this.cognome = cognome;
        this.nome = nome;
    }

    /**
     * @brief Restituisce l'indirizzo email del docente.
     * @return Email univoca del docente.
     */
    public String getEmail() {
        return email;
    }

    /**
     * @brief Restituisce il cognome del docente.
     * @return Cognome del docente.
     */
    public String getCognome() {
        return cognome;
    }

    /**
     * @brief Imposta il cognome del docente.
     * @param cognome Nuovo cognome da assegnare al docente.
     */
    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    /**
     * @brief Restituisce il nome del docente.
     * @return Nome del docente.
     */
    public String getNome() {
        return nome;
    }

    /**
     * @brief Imposta il nome del docente.
     * @param nome Nuovo nome da assegnare al docente.
     */
    public void setNome(String nome) {
        this.nome = nome;
    }

    /**
     * @brief Restituisce il nominativo completo del docente (nome e cognome).
     * @return Stringa contenente il nominativo completo del docente.
     */
    public String getNominativoCompleto() {
        return null;
    }

    /**
     * @brief Confronta questo docente con un altro oggetto per verificarne l'uguaglianza.
     * @param o Oggetto da confrontare con il docente corrente.
     * @return true se gli oggetti rappresentano lo stesso docente, false altrimenti.
     */
    @Override
    public boolean equals(Object o) {
        return false;
    }

    /**
     * @brief Restituisce il codice hash del docente.
     * @return Valore intero rappresentante l'hash del docente.
     */
    @Override
    public int hashCode() {
        return 0;
    }

    /**
     * @brief Restituisce una rappresentazione testuale del docente.
     * @return Stringa descrittiva del docente.
     */
    @Override
    public String toString() {
        return null;
    }
}