package com.battleship.view;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Modal dialog that summarizes the rules of the game.
 *
 * <p>It is opened from the <strong>Ayuda</strong> button and the {@code F1}
 * shortcut available in {@link GameView}. The dialog only displays reference
 * information and never changes the state of the match. Its content is defined
 * in {@code help-dialog.fxml} and can be edited with Scene Builder.</p>
 *
 * @author Batalla Naval team
 */
public final class HelpDialog extends Dialog<Void> {

    private static final String STYLESHEET = "/com/battleship/view/game.css";

    @FXML
    private VBox helpContent;

    /**
     * Creates the rules dialog.
     *
     * @param owner owner window, may be {@code null}
     */
    public HelpDialog(Window owner) {
        if (owner != null) {
            initOwner(owner);
        }
        setTitle("Ayuda · Reglas de la batalla");
        setResizable(false);

        DialogPane pane = getDialogPane();
        pane.getStyleClass().addAll("app-dialog", "help-dialog");
        if (HelpDialog.class.getResource(STYLESHEET) != null) {
            pane.getStylesheets().add(
                    HelpDialog.class.getResource(STYLESHEET).toExternalForm());
        }
        ButtonType close = new ButtonType("Cerrar", ButtonBar.ButtonData.CANCEL_CLOSE);
        pane.getButtonTypes().add(close);
        pane.setContent(loadContent());
    }

    private VBox loadContent() {
        FXMLLoader loader = new FXMLLoader(HelpDialog.class.getResource("help-dialog.fxml"));
        loader.setController(this);
        try {
            return loader.load();
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo cargar help-dialog.fxml", exception);
        }
    }
}
