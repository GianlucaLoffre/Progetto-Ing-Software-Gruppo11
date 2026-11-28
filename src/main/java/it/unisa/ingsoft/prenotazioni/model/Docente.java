package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;

public class Docente implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String email;
    private String cognome;
    private String nome;

    public Docente(String email, String cognome, String nome) {
        this.email = email;
        this.cognome = cognome;
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(String cognome) {
        this.cognome = cognome;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getNominativoCompleto() {
        return null;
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