package it.unisa.ingsoft.prenotazioni.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalTime;

public class Prenotazione implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String id;
    private FasciaOraria fasciaOraria;
    private TipologiaAttivita tipologia;
    private String titolo;
    private Integer partecipantiAttesi;

    private Aula aula;
    private Docente docente;
    private String idSerie;

    public Prenotazione(String id, FasciaOraria fasciaOraria, TipologiaAttivita tipologia,
                        String titolo, Integer partecipantiAttesi, Aula aula, Docente docente) {
        this.id = id;
        this.fasciaOraria = fasciaOraria;
        this.tipologia = tipologia;
        this.titolo = titolo;
        this.partecipantiAttesi = partecipantiAttesi;
        this.aula = aula;
        this.docente = docente;
    }

    public String getId() {
        return id;
    }

    public FasciaOraria getFasciaOraria() {
        return fasciaOraria;
    }

    public void setFasciaOraria(FasciaOraria fasciaOraria) {
        this.fasciaOraria = fasciaOraria;
    }

    public LocalDate getData() {
        return null;
    }

    public LocalTime getOraInizio() {
        return null;
    }

    public LocalTime getOraFine() {
        return null;
    }

    public TipologiaAttivita getTipologia() {
        return tipologia;
    }

    public void setTipologia(TipologiaAttivita tipologia) {
        this.tipologia = tipologia;
    }

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(String titolo) {
        this.titolo = titolo;
    }

    public Integer getPartecipantiAttesi() {
        return partecipantiAttesi;
    }

    public void setPartecipantiAttesi(Integer partecipantiAttesi) {
        this.partecipantiAttesi = partecipantiAttesi;
    }

    public Aula getAula() {
        return aula;
    }

    public void setAula(Aula aula) {
        this.aula = aula;
    }

    public Docente getDocente() {
        return docente;
    }

    public void setDocente(Docente docente) {
        this.docente = docente;
    }

    public String getIdSerie() {
        return idSerie;
    }

    public void setIdSerie(String idSerie) {
        this.idSerie = idSerie;
    }

    public boolean isRicorrente() {
        return false;
    }

    public boolean siSovrappone(FasciaOraria altraFascia) {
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