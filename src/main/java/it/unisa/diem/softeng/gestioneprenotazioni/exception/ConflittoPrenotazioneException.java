/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 *
 * @author LC
 */
public class ConflittoPrenotazioneException extends GestioneException{

    /**
     * Creates a new instance of <code>ConflittoPrenotazioneException</code>
     * without detail message.
     */
    public ConflittoPrenotazioneException() {
    }

    /**
     * Constructs an instance of <code>ConflittoPrenotazioneException</code>
     * with the specified detail message.
     *
     * @param msg the detail message.
     */
    public ConflittoPrenotazioneException(String msg) {
        super(msg);
    }
}
