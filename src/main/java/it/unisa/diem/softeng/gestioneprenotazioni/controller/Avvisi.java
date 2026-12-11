package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

// Raccoglie le finestre di avviso usate da tutte le schede.
// I metodi sono statici: si chiamano con Avvisi.errore(...) senza creare oggetti.
public class Avvisi {

    // Mostra una finestra di errore con il messaggio indicato
    public static void errore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    // Mostra una finestra di conferma; restituisce true se l'utente preme OK
    public static boolean conferma(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conferma");
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        // showAndWait restituisce il pulsante premuto; se non ce n'è nessuno vale come Annulla
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }
}
