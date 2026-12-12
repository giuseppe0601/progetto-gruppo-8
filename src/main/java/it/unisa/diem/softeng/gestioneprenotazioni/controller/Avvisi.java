/**
 * @file Avvisi.java
 * @brief Classe Avvisi del package controller.
 *
 * @author Giuseppe Guerriero
 */
package it.unisa.diem.softeng.gestioneprenotazioni.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;

/**
 * @brief Finestre di avviso usate da tutte le schede.
 *
 * Qui stanno tutti gli alert (errore, conferma, informazione), così i
 * controller non ripetono lo stesso codice. I metodi sono statici:
 * si chiamano con Avvisi.errore(...) senza creare oggetti.
 */
public class Avvisi {

    /**
     * @brief Mostra una finestra di errore.
     *
     * La finestra resta aperta finché l'utente non preme OK.
     *
     * @param[in] messaggio testo dell'errore da mostrare
     */
    public static void errore(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Errore");
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * @brief Chiede all'utente di confermare un'operazione.
     *
     * Mostra una finestra con i pulsanti OK e Annulla e aspetta la risposta.
     *
     * @param[in] messaggio domanda da mostrare all'utente
     * @return true se l'utente preme OK, false se preme Annulla o chiude la
     * finestra
     */
    public static boolean conferma(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Conferma");
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        // showAndWait restituisce il pulsante premuto; se non ce n'è nessuno vale come Annulla
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * @brief Chiede come eliminare una prenotazione che fa parte di una serie.
     *
     * Mostra i pulsanti "Solo questa", "Anche le successive" e "Annulla".
     * Chiudere la finestra vale come Annulla.
     *
     * @param[in] messaggio testo da mostrare
     * @return 1 = solo questa, 2 = questa e le successive, 0 = annulla
     */
    public static int sceltaSerie(String messaggio) {
        ButtonType soloQuesta = new ButtonType("Solo questa");
        ButtonType serie = new ButtonType("Anche le successive");
        ButtonType annulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, messaggio, soloQuesta, serie, annulla);
        alert.setTitle("Elimina prenotazione");
        alert.setHeaderText(null);

        ButtonType scelta = alert.showAndWait().orElse(annulla);

        if (scelta == soloQuesta) {
            return 1;
        }
        if (scelta == serie) {
            return 2;
        }
        return 0;
    }

    /**
     * @brief Mostra una finestra informativa.
     *
     * La finestra resta aperta finché l'utente non preme OK.
     *
     * @param[in] messaggio testo da mostrare
     */
    public static void informazione(String messaggio) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Informazione");
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }
}
