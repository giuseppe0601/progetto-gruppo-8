/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diem.softeng.gestioneprenotazioni.exception;

/**
 *
 * @author giuseppeguerriero
 */
public class GestioneException extends Exception {

    /**
     * Creates a new instance of <code>GestioneException</code> without detail
     * message.
     */
    public GestioneException() {
    }

    /**
     * Constructs an instance of <code>GestioneException</code> with the
     * specified detail message.
     *
     * @param msg the detail message.
     */
    public GestioneException(String msg) {
        super(msg);
    }
}
