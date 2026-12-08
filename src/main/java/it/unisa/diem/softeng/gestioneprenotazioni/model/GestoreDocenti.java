/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.ElementoDuplicatoException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 *
 * @author giuseppeguerriero
 */
public class GestoreDocenti {

    private final Archivio archivio;
    private final GestorePrenotazioni gestorePrenotazioni;

    public GestoreDocenti(Archivio archivio, GestorePrenotazioni gestorePrenotazioni) {

        this.archivio = archivio;
        this.gestorePrenotazioni = gestorePrenotazioni;

    }

    public List<Docente> getDocenti() {

        return archivio.getDocenti();

    }

    public List<Docente> cerca(String s) {

        Iterator<Docente> i = this.archivio.getDocenti().iterator();
        List<Docente> trovati = new ArrayList<>();
        while (i.hasNext()) {

            Docente d = i.next();
            if (d.getNome().toLowerCase().contains(s.toLowerCase())
                    || d.getCognome().toLowerCase().contains(s.toLowerCase())
                    || d.getEmail().toLowerCase().contains(s.toLowerCase())) {

                trovati.add(d);

            }

        }

        return trovati;

    }

    public void aggiungi(Docente nuovo) throws ElementoDuplicatoException {

        if (archivio.getDocenti().contains(nuovo)) {

            throw new ElementoDuplicatoException("Non è possibile aggiungere il docente " + nuovo
                    + " perché l'email " + nuovo.getEmail() + " è già assegnata a un altro docente.");

        }

        archivio.aggiungiDocente(nuovo);

    }

    public void modifica(Docente docente, String email, String nome, String cognome)
            throws ElementoDuplicatoException, DatiNonValidiException {

        if (!email.equalsIgnoreCase(docente.getEmail()) && esisteEmail(email)) {
            throw new ElementoDuplicatoException("Non è possibile modificare il docente " + docente
                    + " perché l'email " + email + " è già assegnata a un altro docente.");
        }

        docente.aggiornaDati(email, cognome, nome);

    }

    public int contaPrenotazioniFuture(Docente docente) {

        return this.gestorePrenotazioni.contaFuture(docente);

    }

    public int elimina(Docente docente) {

        int numeroPrenotazioniEliminate = this.gestorePrenotazioni.eliminaFuture(docente);
        archivio.rimuoviDocente(docente);

        return numeroPrenotazioniEliminate;

    }

    private boolean esisteEmail(String email) {

        Iterator<Docente> i = this.archivio.getDocenti().iterator();

        while (i.hasNext()) {

            Docente d = i.next();
            if (email.equalsIgnoreCase(d.getEmail())) {

                return true;

            }

        }

        return false;

    }

}
