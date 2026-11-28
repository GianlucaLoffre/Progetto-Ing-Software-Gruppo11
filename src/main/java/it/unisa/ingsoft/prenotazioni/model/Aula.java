package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.util.Set;

public class Aula implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String codiceIdentificativo;
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    private StatoAula stato;
    private Set<Dotazioni> dotazioni;

    public Aula(String codiceIdentificativo, String nome, String edificio, int piano,
                int capienza, StatoAula stato, Set<Dotazioni> dotazioni) {
        this.codiceIdentificativo = codiceIdentificativo;
        this.nome = nome;
        this.edificio = edificio;
        this.piano = piano;
        this.capienza = capienza;
        this.stato = stato;
        this.dotazioni = dotazioni;
    }

    public String getCodiceIdentificativo() {
        return codiceIdentificativo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEdificio() {
        return edificio;
    }

    public void setEdificio(String edificio) {
        this.edificio = edificio;
    }

    public int getPiano() {
        return piano;
    }

    public void setPiano(int piano) {
        this.piano = piano;
    }

    public int getCapienza() {
        return capienza;
    }

    public void setCapienza(int capienza) {
        this.capienza = capienza;
    }

    public StatoAula getStato() {
        return stato;
    }

    public void setStato(StatoAula stato) {
        this.stato = stato;
    }

    public Set<Dotazioni> getDotazioni() {
        return dotazioni;
    }

    public void setDotazioni(Set<Dotazioni> dotazioni) {
        this.dotazioni = dotazioni;
    }

    public boolean aggiungiDotazione(Dotazioni dotazione) {
        return false;
    }

    public boolean rimuoviDotazione(Dotazioni dotazione) {
        return false;
    }

    public boolean isAgibile() {
        return false;
    }

    @Override
    public boolean equals(Object o) {
        return false;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public String toString() {
        return null;
    }
}
