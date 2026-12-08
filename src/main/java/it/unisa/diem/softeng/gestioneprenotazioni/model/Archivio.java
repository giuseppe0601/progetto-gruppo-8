package it.unisa.diem.softeng.gestioneprenotazioni.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Archivio  implements Serializable{
   
    
    private final List<Docente> docenti;
    
    
    private final List<Aula> aule;
    
    
    private final List<Prenotazione> prenotazioni;
    
    
    public Archivio(List<Docente> docenti, List<Aula> aule, List<Prenotazione> prenotazioni){
        this.docenti = new ArrayList<>(docenti);
        this.aule = new ArrayList<>(aule);
        this.prenotazioni = new ArrayList<>(prenotazioni);
    }
    
    
    public List<Docente> getDocenti() {
        return Collections.unmodifiableList(docenti);
    }
    
    
    public List<Aula> getAule() {
        return Collections.unmodifiableList(aule);
    }
    
    
    public List<Prenotazione> getPrenotazioni() {
        return Collections.unmodifiableList(prenotazioni);
    }
    
    
    void aggiungiDocente(Docente d){
        this.docenti.add(d);
    }
    
    
    void aggiungiAula(Aula a){
        this.aule.add(a);
    }
    
    
    void aggiungiPrenotazione(Prenotazione p){
        this.prenotazioni.add(p);
    }
    
    
    void rimuoviDocente(Docente d){
        this.docenti.remove(d);
    }
    
    
    void rimuoviAula(Aula a){
        this.aule.remove(a);
    }
}
