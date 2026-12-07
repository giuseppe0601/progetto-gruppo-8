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
public class PersistenzaException extends GestioneException{

    /**
     * Creates a new instance of <code>PersistenzaException</code> without
     * detail message.
     */
    public PersistenzaException() {
    }

    /**
     * Constructs an instance of <code>PersistenzaException</code> with the
     * specified detail message.
     *
     * @param msg the detail message.
     */
    public PersistenzaException(String msg) {
        super(msg);
    }
}
