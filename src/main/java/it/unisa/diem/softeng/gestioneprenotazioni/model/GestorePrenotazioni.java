/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;

import java.time.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 *
 * @author Vincenzo D'Amore
 */
public class GestorePrenotazioni {
    private final Archivio archivio;
    
        public GestorePrenotazioni(Archivio archivio){
            this.archivio = archivio;
        }
        
        public List getPrenotazioni(){
            return this.archivio.getPrenotazioni();
        }
        
        public List Filtra(Aula aula, Docente docente){
            if(aula == null && docente == null)
                return this.getPrenotazioni();
            
            ArrayList<Prenotazione>filtrato = new ArrayList<>();
            Iterator <Prenotazione> i = this.archivio.getPrenotazioni().iterator();
            
            if(aula == null){
                while(i.hasNext()){
                    Prenotazione p = i.next();
                    if(p.getDocente().equals(docente))
                        filtrato.add(p);
                }
            }
            
            if(docente == null){
                while(i.hasNext()){
                    Prenotazione p = i.next();
                    if(p.getAula().equals(aula))
                        filtrato.add(p);
                }
            }
            
            while(i.hasNext()){
                Prenotazione p = i.next();
                if(p.getAula().equals(aula) && p.getDocente().equals(docente))
                    filtrato.add(p);
            }
            
            return filtrato; 
        }
        
        public ArrayList cercaAuleLibere(LocalDate data, LocalTime inizio, LocalTime fine) throws DatiNonValidiException{  // rivedi tutto dopo pk sto qua da 3 ore
            if (inizio.isAfter(fine))            //da rivedere: posso prenotare a mezzanotte?
                throw new DatiNonValidiException();
            
            ArrayList<Prenotazione> libere = new ArrayList<>();    
            Iterator <Prenotazione> i = this.archivio.getPrenotazioni().iterator();
            
            while(i.hasNext()){
                Prenotazione p = i.next();
                if (isLibera(p.getAula(),p.getData(),p.getOraInizio(),p.getOraFine()))                      
                    libere.add(p);
            }
            
            return libere;
        }
        
        public void inserisci(Prenotazione nuova) throws ConflittoPrenotazioneException{
            if(controllaConflitti(nuova))
                throw new ConflittoPrenotazioneException();
            else
                this.getPrenotazioni().add(nuova);
        }
        
        public List<Prenotazione> inserisciRicorrente(Prenotazione prima, LocalDate dataTermine) throws GestioneException{
         
                List nuova = new ArrayList();
                LocalDate scadenza = prima.getData();  //esiste sicuramente un nome più appropriato
                Prenotazione curr = new Prenotazione(prima.getAula(),prima.getDocente(),prima.getTipo(),prima.getDenominazione(),prima.getData(),prima.getOraInizio(),prima.getOraFine(),nuovoIdSerie(),dataTermine); 
                // mi serve curr per aggiungere il serie ID
                
                if(controllaConflitti(curr))
                        throw new ConflittoPrenotazioneException();
                    else{
                        nuova.add(curr);
                    }
                
                while(scadenza.isBefore(dataTermine)){
                    scadenza = scadenza.plusDays(7);
                    if(controllaConflitti(curr))
                        throw new ConflittoPrenotazioneException();
                    else{ //succ è uguale a prima , ma la data è scadenza e l è lo stesso di curr
                        Prenotazione succ = new Prenotazione(prima.getAula(),prima.getDocente(),prima.getTipo(),prima.getDenominazione(),scadenza,prima.getOraInizio(),prima.getOraFine(),curr.getIdSerie(),dataTermine);
                    }      
                }
            return nuova;
        }
               
        public void elimina(Prenotazione p){
            this.getPrenotazioni().remove(p);
        }
      
        public int eliminaSerieDa(Prenotazione p){
            Iterator <Prenotazione> i = this.getPrenotazioni().iterator();
            int cont=0;
            int id = p.getIdSerie();
          
            while(i.hasNext()){
              Prenotazione curr =i.next();
              if (id == curr.getIdSerie() ){
                  this.elimina(curr);
                  cont++;
              }
            }
          
          return cont;
      }
      
        public int contaFuture(Docente d){
            Iterator <Prenotazione> i = this.getPrenotazioni().iterator();
            int cont=0;
          
            while(i.hasNext()){
                Prenotazione curr =i.next();
                if (d.equals(curr.getDocente()) )
                  cont++;
              
          }
          
          return cont;
        }
     
        public int contaFuture(Aula a){
            Iterator <Prenotazione> i = this.getPrenotazioni().iterator();
            int cont=0;
          
            while(i.hasNext()){
                Prenotazione curr =i.next();
                if (a.equals(curr.getAula() && curr.isFutura(now())) )  //da rivedere come usare now
                    cont++;
              
            }
          
            return cont;
        }
     
        public int eliminaFuture(Docente d){
            int cont =0;
            Iterator <Prenotazione> i = this.archivio.getPrenotazioni().iterator();
        
            while (i.hasNext()) {
                Prenotazione p = i.next();

                if (p.getAula().equals(d)) {
                    elimina(p);
                    cont++;
                }
            }
        
        return cont;
        }
     
         public int eliminaFuture(Aula a){
        int cont =0;
        Iterator <Prenotazione> i = this.archivio.getPrenotazioni().iterator();
        
        while (i.hasNext()) {
            Prenotazione p = i.next();

            if (p.getAula().equals(a)) {
                elimina(p);
                cont++;
            }
        }
        
        return cont;
    }
        
     private boolean controllaConflitti(Prenotazione nuova){
        if (isLibera(nuova.getAula(),nuova.getData(),nuova.getOraInizio(),nuova.getOraFine()))         // il docente non deve avere 2 prenotazioni, da rivedere
             return true;
        else 
            return false;   // il metodo doveva lanciare eccezione, ho cambiato il funzionamento 
     
     }
     
     private boolean isLibera(Aula aula, LocalDate data, LocalTime inizio, LocalTime fine){
         Iterator <Prenotazione> i = this.archivio.getPrenotazioni().iterator();
            
            while (i.hasNext()) {
        Prenotazione p = i.next();

        if (p.getAula().equals(aula) && p.getData().equals(data)) {
            
            if (inizio.isBefore(p.getOraFine()) && fine.isAfter(p.getOraInizio())) {
                return false;
            }
        }
    }
             return true;
     }
     
     private int nuovoIdSerie(){
         return 2; //da vedere
     }
}
