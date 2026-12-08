/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.model;
import it.unisa.diem.softeng.gestioneprenotazioni.exception.DatiNonValidiException;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 *
 * @author Vincenzo D'Amore
 */
public class GestoreAule {
    private final Archivio archivio; 
    private final GestorePrenotazioni gestorePrenotazioni;
    
    public GestoreAule(Archivio archivio, GestorePrenotazioni gestorePrenotazioni){
        this.archivio = archivio;
        this.gestorePrenotazioni= gestorePrenotazioni;
    }
    
    public ArrayList cerca(String nome, String codice){
        ArrayList result= new ArrayList();
        Iterator <Aula> i = this.archivio.getAule().iterator(); 
        
        
        while(i.hasNext()){
            Aula a = i.next();
            if (a.getNome().toLowerCase().matches(nome.toLowerCase()) || a.getCodice().toLowerCase().matches(codice.toLowerCase()))
                result.add(a);
        }
        return result;
    }
    
    public ArrayList cerca(int capienzaMinima){
        ArrayList result= new ArrayList();
        Iterator <Aula> i = this.archivio.getAule().iterator(); 
        
        while(i.hasNext()){
            Aula a = i.next();
            if (a.getCapienza()>= capienzaMinima )
                result.add(a);
        }
        return result;
    }
    
    public void aggiungi(Aula nuova) {   
        controllaCodiceUnico(nuova.getCodice());
        this.archivio.getAule().add(nuova);
    }
    
    public void modifica(Aula aula, String codice, String nome, String edificio, int piano, int capienza) throws DatiNonValidiException{
        Iterator <Aula> i = this.archivio.getAule().iterator(); 
        
        while(i.hasNext()){
            Aula a = i.next();
            if (a.equals(aula)){
                a.aggiornaDati(codice, nome, edificio,piano, capienza);
                break;
            }
        }
        System.out.println("Aula non trovata");  //serve un exception?
    }
        
    public void elimina(Aula aula){
        int cont =this.gestorePrenotazioni.eliminaFuture(aula);
        if (cont>0)
            System.out.println("Eliminate "+cont+" prenotazioni");
        this.archivio.getAule().remove(aula) ;
    }
         
    public int contaPrenotazioniFuture(Aula aula){
        int cont =0;
             
        Iterator <Prenotazione> i = this.archivio.getPrenotazioni().iterator();
             
        while(i.hasNext()){
            Prenotazione p = i.next();
            if (p.getAula().equals(aula))
                cont++;
        }
            return cont;
    }
         
    private void controllaCodiceUnico(String codice) throws ElementoDuplicatoException{
        Iterator <Aula> i = this.archivio.getAule().iterator();
             
        while(i.hasNext()){
            Aula a = i.next();
            if (a.getCodice().matches(codice))
                throw ElementoDuplicatoException;
        }
        
    }
}

